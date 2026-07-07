package com.meckeys.ecommerce.controller;

import com.meckeys.ecommerce.auth.CustomUserDetails;
import com.meckeys.ecommerce.dto.request.CreateReviewRequest;
import com.meckeys.ecommerce.dto.request.UpdateReviewRequest;
import com.meckeys.ecommerce.dto.response.ReviewResponse;
import com.meckeys.ecommerce.service.ReviewService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@SecurityRequirement(name = "Bearer Authentication")
@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReviewResponse create(
            @Valid @RequestBody CreateReviewRequest request) {

        CustomUserDetails user =
                (CustomUserDetails)
                        Objects.requireNonNull(SecurityContextHolder.getContext()
                                        .getAuthentication())
                                .getPrincipal();

        assert user != null;
        return reviewService.create(
                request,
                user.getUserId());
    }

    @PutMapping("/{id}")
    public ReviewResponse update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateReviewRequest request) {

        CustomUserDetails user =
                (CustomUserDetails)
                        Objects.requireNonNull(SecurityContextHolder.getContext()
                                        .getAuthentication())
                                .getPrincipal();

        assert user != null;
        return reviewService.update(
                id,
                request,
                user.getUserId());
    }

    @GetMapping("/product/{productId}")
    public List<ReviewResponse> getByProduct(
            @PathVariable Long productId) {

        return reviewService.getByProduct(productId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable Long id) {

        reviewService.delete(id);
    }
}