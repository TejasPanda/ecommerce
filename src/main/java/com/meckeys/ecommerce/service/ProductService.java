package com.meckeys.ecommerce.service;

import com.meckeys.ecommerce.dto.request.CreateProductRequest;
import com.meckeys.ecommerce.dto.request.ProductSearchRequest;
import com.meckeys.ecommerce.dto.request.UpdateProductRequest;
import com.meckeys.ecommerce.dto.response.PageResponse;
import com.meckeys.ecommerce.dto.response.ProductResponse;

import java.util.List;

public interface ProductService {

    ProductResponse create(CreateProductRequest request);

    ProductResponse getById(Long id);

    List<ProductResponse> getAll();

    ProductResponse update(Long id,
                           UpdateProductRequest request);

    void delete(Long id);
    PageResponse<ProductResponse> search(ProductSearchRequest request);
}