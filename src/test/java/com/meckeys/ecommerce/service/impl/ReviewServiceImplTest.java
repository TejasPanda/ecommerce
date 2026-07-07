package com.meckeys.ecommerce.service.impl;

import com.meckeys.ecommerce.dto.request.CreateReviewRequest;
import com.meckeys.ecommerce.dto.request.UpdateReviewRequest;
import com.meckeys.ecommerce.dto.response.ReviewResponse;
import com.meckeys.ecommerce.exception.DuplicateResourceException;
import com.meckeys.ecommerce.exception.ResourceNotFoundException;
import com.meckeys.ecommerce.generated.tables.pojos.Products;
import com.meckeys.ecommerce.generated.tables.pojos.Reviews;
import com.meckeys.ecommerce.generated.tables.pojos.Users;
import com.meckeys.ecommerce.mapper.ReviewMapper;
import com.meckeys.ecommerce.repository.ProductRepository;
import com.meckeys.ecommerce.repository.ReviewRepository;
import com.meckeys.ecommerce.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewServiceImplTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ReviewMapper reviewMapper;

    @InjectMocks
    private ReviewServiceImpl reviewService;

    @Test
    void create_WhenRequestIsValid_CreatesReviewAndRecalculatesRating() {
        Long currentUserId = 10L;
        CreateReviewRequest request = CreateReviewRequest.builder()
                .productId(100L)
                .rating(5)
                .comment("Great keyboard")
                .build();
        Products product = product(100L);
        Users user = user(currentUserId);
        Reviews mappedReview = review(null, 100L, null, 5);
        Reviews savedReview = review(1L, 100L, currentUserId, 5);
        ReviewResponse expected = ReviewResponse.builder()
                .id(1L)
                .productId(100L)
                .userId(currentUserId)
                .rating(5)
                .build();

        when(productRepository.findByIdOrThrow(100L)).thenReturn(product);
        when(userRepository.findByIdOrThrow(currentUserId)).thenReturn(user);
        when(reviewRepository.existsByUserIdAndProductId(currentUserId, 100L)).thenReturn(false);
        when(reviewMapper.toPojo(request)).thenReturn(mappedReview);
        when(reviewRepository.insert(mappedReview)).thenReturn(savedReview);
        when(reviewMapper.toResponse(savedReview)).thenReturn(expected);

        ReviewResponse response = reviewService.create(request, currentUserId);

        assertThat(response).isSameAs(expected);
        assertThat(mappedReview.getUserId()).isEqualTo(currentUserId);
        verify(reviewRepository).insert(mappedReview);
        verify(reviewRepository).updateRatingStatistics(100L);
        verify(reviewMapper).toResponse(savedReview);
    }

    @Test
    void create_WhenUserAlreadyReviewedProduct_ThrowsDuplicateResourceException() {
        Long currentUserId = 10L;
        CreateReviewRequest request = CreateReviewRequest.builder()
                .productId(100L)
                .rating(4)
                .build();

        when(productRepository.findByIdOrThrow(100L)).thenReturn(product(100L));
        when(userRepository.findByIdOrThrow(currentUserId)).thenReturn(user(currentUserId));
        when(reviewRepository.existsByUserIdAndProductId(currentUserId, 100L)).thenReturn(true);

        assertThatThrownBy(() -> reviewService.create(request, currentUserId))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessage("You have already reviewed this product.");

        verify(reviewRepository).existsByUserIdAndProductId(currentUserId, 100L);
        verify(reviewRepository, never()).insert(org.mockito.ArgumentMatchers.any(Reviews.class));
        verify(reviewRepository, never()).updateRatingStatistics(100L);
        verifyNoInteractions(reviewMapper);
    }

    @Test
    void update_WhenReviewBelongsToCurrentUser_UpdatesReviewAndRecalculatesRating() {
        Long reviewId = 1L;
        Long currentUserId = 10L;
        UpdateReviewRequest request = UpdateReviewRequest.builder()
                .rating(3)
                .comment("Updated comment")
                .build();
        Reviews existingReview = review(reviewId, 100L, currentUserId, 5);
        Reviews updatedReview = review(reviewId, 100L, currentUserId, 3);
        ReviewResponse expected = ReviewResponse.builder()
                .id(reviewId)
                .productId(100L)
                .userId(currentUserId)
                .rating(3)
                .build();

        when(reviewRepository.findByIdAndUserId(reviewId, currentUserId))
                .thenReturn(Optional.of(existingReview));
        when(reviewRepository.update(existingReview)).thenReturn(updatedReview);
        when(reviewMapper.toResponse(updatedReview)).thenReturn(expected);

        ReviewResponse response = reviewService.update(reviewId, request, currentUserId);

        assertThat(response).isSameAs(expected);
        verify(reviewMapper).updateEntity(request, existingReview);
        verify(reviewRepository).update(existingReview);
        verify(reviewRepository).updateRatingStatistics(100L);
        verify(reviewMapper).toResponse(updatedReview);
    }

    @Test
    void update_WhenReviewBelongsToAnotherUser_ThrowsResourceNotFoundException() {
        Long reviewId = 1L;
        Long currentUserId = 10L;
        UpdateReviewRequest request = UpdateReviewRequest.builder()
                .rating(2)
                .build();

        when(reviewRepository.findByIdAndUserId(reviewId, currentUserId))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> reviewService.update(reviewId, request, currentUserId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Review not found.");

        verify(reviewRepository).findByIdAndUserId(reviewId, currentUserId);
        verify(reviewRepository, never()).update(org.mockito.ArgumentMatchers.any(Reviews.class));
        verify(reviewRepository, never()).updateRatingStatistics(org.mockito.ArgumentMatchers.anyLong());
        verifyNoInteractions(reviewMapper);
    }

    @Test
    void delete_WhenReviewExists_DeletesReviewAndRecalculatesRating() {
        Reviews existingReview = review(1L, 100L, 10L, 4);
        when(reviewRepository.findById(1L)).thenReturn(Optional.of(existingReview));

        reviewService.delete(1L);

        verify(reviewRepository).deleteById(1L);
        verify(reviewRepository).updateRatingStatistics(100L);
    }

    @Test
    void delete_WhenReviewDoesNotExist_ThrowsResourceNotFoundException() {
        when(reviewRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reviewService.delete(1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Review not found.");

        verify(reviewRepository).findById(1L);
        verify(reviewRepository, never()).deleteById(1L);
        verify(reviewRepository, never()).updateRatingStatistics(org.mockito.ArgumentMatchers.anyLong());
    }

    private static Products product(Long id) {
        Products product = new Products();
        product.setId(id);
        product.setName("Keyboard");
        return product;
    }

    private static Users user(Long id) {
        Users user = new Users();
        user.setId(id);
        user.setEmail("customer@example.com");
        return user;
    }

    private static Reviews review(Long id, Long productId, Long userId, int rating) {
        Reviews review = new Reviews();
        review.setId(id);
        review.setProductId(productId);
        review.setUserId(userId);
        review.setRating((byte) rating);
        review.setComment("Review comment");
        return review;
    }
}
