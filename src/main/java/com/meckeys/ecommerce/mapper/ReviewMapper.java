package com.meckeys.ecommerce.mapper;

import com.meckeys.ecommerce.dto.request.CreateReviewRequest;
import com.meckeys.ecommerce.dto.request.UpdateReviewRequest;
import com.meckeys.ecommerce.dto.response.ReviewResponse;
import com.meckeys.ecommerce.generated.tables.pojos.Reviews;
import org.springframework.stereotype.Component;

@Component
public class ReviewMapper {

    public Reviews toPojo(CreateReviewRequest request) {

        Reviews review = new Reviews();

        review.setRating(
                request.getRating() == null
                        ? null
                        : request.getRating().byteValue()
        );

        review.setComment(request.getComment());
        review.setProductId(request.getProductId());

        return review;
    }

    public void updateEntity(UpdateReviewRequest request,
                             Reviews review) {

        review.setRating(
                request.getRating() == null
                        ? null
                        : request.getRating().byteValue()
        );
        review.setComment(request.getComment());
    }

    public ReviewResponse toResponse(Reviews review) {

        return ReviewResponse.builder()
                .id(review.getId())
                .rating(
                        review.getRating() == null
                                ? null
                                : review.getRating().intValue()
                )
                .comment(review.getComment())
                .productId(review.getProductId())
                .userId(review.getUserId())
                .createdAt(review.getCreatedAt())
                .updatedAt(review.getUpdatedAt())
                .build();
    }
}