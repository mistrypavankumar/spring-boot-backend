package com.ecom.user.dto.user;

import com.ecom.user.model.Address;
import lombok.Data;

@Data
public class UserUpdateRequest {
    private String firstName;
    private String lastName;
    private Address address;
    private String phoneNumber;
}

