package com.meckeys.ecommerce.service.impl;

import com.meckeys.ecommerce.auth.CustomUserDetails;
import com.meckeys.ecommerce.auth.JwtService;
import com.meckeys.ecommerce.dto.request.LoginRequest;
import com.meckeys.ecommerce.dto.request.RegisterRequest;
import com.meckeys.ecommerce.dto.response.LoginResponse;
import com.meckeys.ecommerce.dto.response.UserResponse;
import com.meckeys.ecommerce.service.AuthService;
import com.meckeys.ecommerce.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserService userService;

    private final AuthenticationManager authenticationManager;

    private final JwtService jwtService;

    @Override
    public UserResponse register(RegisterRequest request) {

        return userService.register(request);
    }

    @Override
    public LoginResponse login(LoginRequest request) {

        var authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.getEmail(),
                                request.getPassword()
                        )
                );

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        String token =
                jwtService.generateToken(userDetails);

        return LoginResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .build();
    }
}