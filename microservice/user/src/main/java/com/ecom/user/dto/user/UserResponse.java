package com.ecom.user.dto.user;

import com.ecom.user.dto.address.AddressDTO;
import com.ecom.user.model.UserRole;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Data
@Builder
@Getter
@Setter
public class UserResponse {
    private Long id;
    private String firstName;
    private String keyClockId;
    private String username;
    private String lastName;
    private String email;
    private String phoneNumber;
    private UserRole role;
    private AddressDTO address;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
