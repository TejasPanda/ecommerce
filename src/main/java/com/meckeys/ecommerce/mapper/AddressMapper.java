package com.meckeys.ecommerce.mapper;

import com.meckeys.ecommerce.dto.request.AddressRequest;
import com.meckeys.ecommerce.dto.response.AddressResponse;
import com.meckeys.ecommerce.generated.tables.pojos.Addresses;
import org.springframework.stereotype.Component;

@Component
public class AddressMapper {

    public Addresses toPojo(AddressRequest request) {

        Addresses address = new Addresses();

        address.setLine1(request.getLine1());
        address.setLine2(request.getLine2());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setCountry(request.getCountry());
        address.setPostalCode(request.getPostalCode());

        return address;
    }

    public void updateEntity(AddressRequest request,
                             Addresses address) {

        address.setLine1(request.getLine1());
        address.setLine2(request.getLine2());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setCountry(request.getCountry());
        address.setPostalCode(request.getPostalCode());
    }

    public AddressResponse toResponse(Addresses address) {

        return AddressResponse.builder()
                .id(address.getId())
                .line1(address.getLine1())
                .line2(address.getLine2())
                .city(address.getCity())
                .state(address.getState())
                .country(address.getCountry())
                .postalCode(address.getPostalCode())
                .build();
    }
}