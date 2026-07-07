package com.meckeys.ecommerce.dto.response;

import com.meckeys.ecommerce.enums.Role;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private Long id;

    private String firstName;

    private String lastName;

    private String email;

    private String phone;

    private Role role;

    private AddressResponse billingAddress;

    private AddressResponse shippingAddress;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}