package com.meckeys.ecommerce.mapper;

import com.meckeys.ecommerce.dto.request.CreateCategoryRequest;
import com.meckeys.ecommerce.dto.request.UpdateCategoryRequest;
import com.meckeys.ecommerce.dto.response.CategoryResponse;
import com.meckeys.ecommerce.generated.tables.pojos.Categories;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    public Categories toPojo(CreateCategoryRequest request) {

        Categories category = new Categories();

        category.setName(request.getName());

        return category;
    }

    public void updateEntity(UpdateCategoryRequest request,
                             Categories category) {

        category.setName(request.getName());
    }

    public CategoryResponse toResponse(Categories category) {

        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .build();
    }

}