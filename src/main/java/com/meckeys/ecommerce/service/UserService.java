package com.meckeys.ecommerce.service;

import com.meckeys.ecommerce.dto.request.AdminUpdateUserRequest;
import com.meckeys.ecommerce.dto.request.CreateUserRequest;
import com.meckeys.ecommerce.dto.request.RegisterRequest;
import com.meckeys.ecommerce.dto.request.UpdateUserRequest;
import com.meckeys.ecommerce.dto.response.UserResponse;

import java.util.List;

public interface UserService {

    UserResponse register(RegisterRequest request);

    UserResponse create(CreateUserRequest request);

    UserResponse getById(Long id);

    List<UserResponse> getAll();

    UserResponse update(Long id,
                        AdminUpdateUserRequest request);

    UserResponse updateCurrentUser(Long currentUserId,
                                   UpdateUserRequest request);

    void delete(Long id);
}