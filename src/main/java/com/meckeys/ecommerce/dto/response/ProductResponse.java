package com.meckeys.ecommerce.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {

    private Long id;

    private String name;

    private String description;

    private BigDecimal price;

    private String sku;

    private Integer stockQuantity;

    private BigDecimal averageRating;

    private Integer reviewCount;

    private List<CategoryResponse> categories;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}