package com.meckeys.ecommerce.dto.request;

import com.meckeys.ecommerce.enums.Role;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserRequest {

    @NotBlank
    @Size(max = 100)
    private String firstName;

    @NotBlank
    @Size(max = 100)
    private String lastName;

    @Email
    @NotBlank
    private String email;

    @NotBlank
    @Size(max = 20)
    private String phone;

    @NotBlank
    @Size(min = 8)
    private String password;

    @NotNull
    private Role role;

    @Valid
    private AddressRequest billingAddress;

    @Valid
    private AddressRequest shippingAddress;
}