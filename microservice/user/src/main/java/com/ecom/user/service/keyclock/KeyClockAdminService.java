package com.ecom.user.service.keyclock;

import com.ecom.user.dto.user.UserRequest;

public interface KeyClockAdminService {
    String getAdminAccessToken();
    String createUser(String token, UserRequest userRequest);
}
