package com.meckeys.ecommerce.service.impl;

import com.meckeys.ecommerce.dto.request.CreateReviewRequest;
import com.meckeys.ecommerce.dto.request.UpdateReviewRequest;
import com.meckeys.ecommerce.dto.response.ReviewResponse;
import com.meckeys.ecommerce.exception.DuplicateResourceException;
import com.meckeys.ecommerce.exception.ResourceNotFoundException;
import com.meckeys.ecommerce.generated.tables.pojos.Reviews;
import com.meckeys.ecommerce.mapper.ReviewMapper;
import com.meckeys.ecommerce.repository.ProductRepository;
import com.meckeys.ecommerce.repository.ReviewRepository;
import com.meckeys.ecommerce.repository.UserRepository;
import com.meckeys.ecommerce.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final ReviewMapper reviewMapper;

    @Override
    public ReviewResponse create(CreateReviewRequest request,
                                 Long currentUserId) {

        productRepository.findByIdOrThrow(request.getProductId());

        userRepository.findByIdOrThrow(currentUserId);

        if (reviewRepository.existsByUserIdAndProductId(
                currentUserId,
                request.getProductId())) {

            throw new DuplicateResourceException(
                    "You have already reviewed this product.");
        }

        Reviews review = reviewMapper.toPojo(request);

        review.setUserId(currentUserId);

        review = reviewRepository.insert(review);

        reviewRepository.updateRatingStatistics(
                review.getProductId());

        return reviewMapper.toResponse(review);
    }

    @Override
    public ReviewResponse update(Long id,
                                 UpdateReviewRequest request,
                                 Long currentUserId) {

        Reviews review =
                reviewRepository.findByIdAndUserId(
                                id,
                                currentUserId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Review not found."));

        reviewMapper.updateEntity(request, review);

        review = reviewRepository.update(review);

        reviewRepository.updateRatingStatistics(
                review.getProductId());

        return reviewMapper.toResponse(review);
    }

    @Override
    public List<ReviewResponse> getByProduct(Long productId) {

        productRepository.findByIdOrThrow(productId);

        return reviewRepository.findByProductId(productId)
                .stream()
                .map(reviewMapper::toResponse)
                .toList();
    }

    @Override
    public void delete(Long id) {

        Reviews review =
                reviewRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Review not found."));

        Long productId = review.getProductId();

        reviewRepository.deleteById(id);

        reviewRepository.updateRatingStatistics(productId);
    }
}