package com.meckeys.ecommerce.mapper;

import com.meckeys.ecommerce.dto.request.CreateUserRequest;
import com.meckeys.ecommerce.dto.request.RegisterRequest;
import com.meckeys.ecommerce.dto.request.UpdateUserRequest;
import com.meckeys.ecommerce.dto.response.UserResponse;
import com.meckeys.ecommerce.enums.Role;
import com.meckeys.ecommerce.generated.tables.pojos.Users;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public Users toPojo(RegisterRequest request) {

        Users user = new Users();

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setPassword(request.getPassword());

        return user;
    }

    public Users toPojo(CreateUserRequest request) {

        Users user = new Users();

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setPassword(request.getPassword());

        return user;
    }

    public void updateEntity(UpdateUserRequest request,
                             Users user) {

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
    }

    public UserResponse toResponse(Users user,
                                   Role role) {
        return UserResponse.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(role)
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}