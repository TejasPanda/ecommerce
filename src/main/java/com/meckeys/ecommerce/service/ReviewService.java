package com.meckeys.ecommerce.service;

import com.meckeys.ecommerce.dto.request.CreateReviewRequest;
import com.meckeys.ecommerce.dto.request.UpdateReviewRequest;
import com.meckeys.ecommerce.dto.response.ReviewResponse;

import java.util.List;

public interface ReviewService {

    ReviewResponse create(CreateReviewRequest request,
                          Long currentUserId);

    ReviewResponse update(Long id,
                          UpdateReviewRequest request,
                          Long currentUserId);
    List<ReviewResponse> getByProduct(Long productId);

    void delete(Long id);
}