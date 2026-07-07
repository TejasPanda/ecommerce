package com.meckeys.ecommerce.mapper;

import com.meckeys.ecommerce.dto.request.CreateProductRequest;
import com.meckeys.ecommerce.dto.request.UpdateProductRequest;
import com.meckeys.ecommerce.dto.response.CategoryResponse;
import com.meckeys.ecommerce.dto.response.ProductResponse;
import com.meckeys.ecommerce.generated.tables.pojos.Products;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProductMapper {

    public Products toPojo(CreateProductRequest request) {

        Products product = new Products();

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setSku(request.getSku());
        product.setStockQuantity(request.getStockQuantity());

        return product;
    }

    public void updateEntity(UpdateProductRequest request,
                             Products product) {

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setSku(request.getSku());
        product.setStockQuantity(request.getStockQuantity());
    }

    public ProductResponse toResponse(
            Products product,
            List<CategoryResponse> categories) {

        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .sku(product.getSku())
                .stockQuantity(product.getStockQuantity())
                .averageRating(product.getAverageRating())
                .reviewCount(product.getReviewCount())
                .categories(categories)
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}