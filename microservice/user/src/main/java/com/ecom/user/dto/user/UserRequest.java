package com.ecom.user.dto.user;

import com.ecom.user.model.Address;
import lombok.Data;

@Data
public class UserRequest {
    private String username;
    private String password;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private Address address;
}
