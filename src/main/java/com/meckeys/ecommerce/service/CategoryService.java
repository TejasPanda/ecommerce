package com.meckeys.ecommerce.service;

import com.meckeys.ecommerce.dto.request.CreateCategoryRequest;
import com.meckeys.ecommerce.dto.request.UpdateCategoryRequest;
import com.meckeys.ecommerce.dto.response.CategoryResponse;

import java.util.List;

public interface CategoryService {

    CategoryResponse create(CreateCategoryRequest request);

    CategoryResponse getById(Long id);

    List<CategoryResponse> getAll();

    CategoryResponse update(Long id,
                            UpdateCategoryRequest request);

    void delete(Long id);
}