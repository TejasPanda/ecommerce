package com.meckeys.ecommerce.controller;

import com.meckeys.ecommerce.auth.CustomUserDetails;
import com.meckeys.ecommerce.dto.request.AdminUpdateUserRequest;
import com.meckeys.ecommerce.dto.request.CreateUserRequest;
import com.meckeys.ecommerce.dto.request.UpdateUserRequest;
import com.meckeys.ecommerce.dto.response.UserResponse;
import com.meckeys.ecommerce.service.UserService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@SecurityRequirement(name = "Bearer Authentication")
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(
            @Valid @RequestBody CreateUserRequest request) {

        return userService.create(request);
    }

    @GetMapping("/{id}")
    public UserResponse getById(
            @PathVariable Long id) {

        return userService.getById(id);
    }

    @GetMapping
    public List<UserResponse> getAll() {

        return userService.getAll();
    }

    @PutMapping("/{id}")
    public UserResponse update(
            @PathVariable Long id,
            @Valid @RequestBody AdminUpdateUserRequest request) {

        return userService.update(id, request);
    }

    @PutMapping("/me")
    public UserResponse updateCurrentUser(
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody UpdateUserRequest request) {

        return userService.updateCurrentUser(
                user.getUserId(),
                request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable Long id) {

        userService.delete(id);
    }
}