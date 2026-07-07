package com.meckeys.ecommerce.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewResponse {

    private Long id;

    private Integer rating;

    private String comment;

    private Long productId;

    private Long userId;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}