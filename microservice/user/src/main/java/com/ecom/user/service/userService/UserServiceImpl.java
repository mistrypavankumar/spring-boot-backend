package com.ecom.user.service.userService;

import com.ecom.user.dto.address.AddressDTO;
import com.ecom.user.dto.user.UserRequest;
import com.ecom.user.dto.user.UserResponse;
import com.ecom.user.dto.user.UserUpdateRequest;
import com.ecom.user.mapper.NotNullMapper;
import com.ecom.user.model.Address;
import com.ecom.user.model.User;
import com.ecom.user.repository.UserRepository;
import com.ecom.user.service.keyclock.KeyClockAdminService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final KeyClockAdminService keyClockAdminService;

    @Override
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    @Override
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User Not found"));
        return mapToUserResponse(user);
    }

    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .username(user.getUsername())
                .keyClockId(user.getKeyClockId())
                .role(user.getRole())
                .address(mapToAddressDTO(user.getAddress()))
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .phoneNumber(user.getPhoneNumber())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    private AddressDTO mapToAddressDTO(Address address) {

        if(address == null) {
            return null;
        }

        return AddressDTO.builder()
                .id(address.getId())
                .state(address.getState())
                .street(address.getStreet())
                .zipcode(address.getZipcode())
                .city(address.getCity())
                .country(address.getCountry())
                .build();
    }

    @Override
    public UserResponse createUser(UserRequest userRequest) {
        String token = keyClockAdminService.getAdminAccessToken();
        String keyClockId = keyClockAdminService.createUser(token, userRequest);

        Address address = mapToAddress(userRequest.getAddress());

        User user = User.builder()
                .keyClockId(keyClockId)
                .firstName(userRequest.getFirstName())
                .username(userRequest.getUsername())
                .lastName(userRequest.getLastName())
                .email(userRequest.getEmail())
                .phoneNumber(userRequest.getPhoneNumber())
                .address(address)
                .build();

/*
*     1. Open ecom-app → Users → user — the account configured in keyclock.admin.username.
      2. Go to Role mapping → Assign role → Filter by clients.
      3. Assign realm-management → view-clients.
      4. Ensure realm-management → manage-users is also assigned.
* */
        keyClockAdminService.assignRealmRoleToUser(user.getUsername(), "USER", keyClockId);
        User savedUser = userRepository.save(user);
        return mapToUserResponse(savedUser);
    }

    private Address mapToAddress(Address address) {
        if(address == null){
            return null;
        }

        return Address.builder()
                .street(address.getStreet())
                .zipcode(address.getZipcode())
                .state(address.getState())
                .city(address.getCity())
                .country(address.getCountry())
                .build();
    }

    @Transactional
    @Override
    public Boolean updateUser(Long id, UserUpdateRequest userUpdateRequest) {
        User existingUser = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User Not found"));

        NotNullMapper.setIfNotNull(userUpdateRequest.getFirstName(), existingUser::setFirstName);
        NotNullMapper.setIfNotNull(userUpdateRequest.getLastName(), existingUser::setLastName);
        NotNullMapper.setIfNotNull(userUpdateRequest.getPhoneNumber(), existingUser::setPhoneNumber);

        if(existingUser.getAddress() != null){
            Address existingAddress = existingUser.getAddress();
            Address addressRequest = userUpdateRequest.getAddress();

            NotNullMapper.setIfNotNull(addressRequest.getState(), existingAddress::setStreet);
            NotNullMapper.setIfNotNull(addressRequest.getZipcode(), existingAddress::setZipcode);
            NotNullMapper.setIfNotNull(addressRequest.getState(), existingAddress::setState);
            NotNullMapper.setIfNotNull(addressRequest.getCity(), existingAddress::setCity);
            NotNullMapper.setIfNotNull(addressRequest.getCountry(), existingAddress::setCountry);

            existingUser.setAddress(existingAddress);
        }

        return true;
    }

    @Override
    public List<UserResponse> search(String keyword) {
        List<User> users = userRepository.searchUser(keyword);
        return users.stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }
}
