package com.ecom.user.service.userService;

import com.ecom.user.dto.user.UserRequest;
import com.ecom.user.dto.user.UserResponse;
import com.ecom.user.dto.user.UserUpdateRequest;
import jakarta.transaction.Transactional;

import java.util.List;

public interface UserService {
    List<UserResponse> getAllUsers();
    UserResponse getUserById(Long id);
    UserResponse createUser(UserRequest userRequest);

    @Transactional
    Boolean updateUser(Long id, UserUpdateRequest userUpdateRequest);

    List<UserResponse> search(String keyword);
}
