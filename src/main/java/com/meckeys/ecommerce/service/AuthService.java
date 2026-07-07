package com.meckeys.ecommerce.service;

import com.meckeys.ecommerce.dto.request.LoginRequest;
import com.meckeys.ecommerce.dto.request.RegisterRequest;
import com.meckeys.ecommerce.dto.response.LoginResponse;
import com.meckeys.ecommerce.dto.response.UserResponse;

public interface AuthService {

    UserResponse register(RegisterRequest request);

    LoginResponse login(LoginRequest request);
}