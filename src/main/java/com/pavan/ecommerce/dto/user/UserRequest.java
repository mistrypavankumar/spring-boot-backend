package com.pavan.ecommerce.dto.user;

import com.pavan.ecommerce.model.Address;
import lombok.Data;

@Data
public class UserRequest {
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private Address address;
}
