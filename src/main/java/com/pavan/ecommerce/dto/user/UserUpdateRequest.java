package com.pavan.ecommerce.dto.user;

import com.pavan.ecommerce.model.Address;
import lombok.Data;

@Data
public class UserUpdateRequest {
    private String firstName;
    private String lastName;
    private Address address;
    private String phoneNumber;
}

