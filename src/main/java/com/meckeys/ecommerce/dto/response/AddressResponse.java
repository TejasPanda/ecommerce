package com.meckeys.ecommerce.dto.response;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddressResponse {

    private Long id;

    private String line1;

    private String line2;

    private String city;

    private String state;

    private String country;

    private String postalCode;
}