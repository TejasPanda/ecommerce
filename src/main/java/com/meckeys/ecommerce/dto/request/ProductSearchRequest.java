package com.meckeys.ecommerce.dto.request;

import com.meckeys.ecommerce.enums.ProductSearchMode;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import lombok.*;
import com.meckeys.ecommerce.enums.ProductSortField;
import com.meckeys.ecommerce.enums.SortDirection;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductSearchRequest {

    private String name;

    private List<Long> categoryIds;

    @DecimalMin("0.00")
    private BigDecimal minPrice;

    @DecimalMin("0.00")
    private BigDecimal maxPrice;

    @DecimalMin("0.00")
    private BigDecimal minRating;

    @DecimalMin("0.00")
    private BigDecimal maxRating;

    @Builder.Default
    private Boolean inStockOnly = false;


    @Builder.Default
    private ProductSortField sortBy = ProductSortField.NAME;

    @Builder.Default
    private SortDirection sortDirection = SortDirection.ASC;
    @Min(0)
    @Builder.Default
    private Integer page = 0;

    @Min(1)
    @Builder.Default
    private Integer size = 20;

    @Builder.Default
    private ProductSearchMode categoryMode =
            ProductSearchMode.ANY_CATEGORY;
}