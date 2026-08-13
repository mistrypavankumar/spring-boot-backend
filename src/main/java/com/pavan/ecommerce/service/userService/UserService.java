package com.pavan.ecommerce.service.userService;

import com.pavan.ecommerce.dto.user.UserRequest;
import com.pavan.ecommerce.dto.user.UserResponse;
import com.pavan.ecommerce.dto.user.UserUpdateRequest;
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
