package com.ecom.user.service.keyclock;

import com.ecom.user.dto.user.UserRequest;
import jakarta.transaction.Transactional;

public interface KeyClockAdminService {
    String getAdminAccessToken();

    @Transactional
    String createUser(String token, UserRequest userRequest);

    void assignRealmRoleToUser(String username, String roleName, String userId);
}