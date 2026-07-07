package com.meckeys.ecommerce.service.impl;

import java.util.ArrayList;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.meckeys.ecommerce.dto.request.CreateProductRequest;
import com.meckeys.ecommerce.dto.request.ProductSearchRequest;
import com.meckeys.ecommerce.dto.request.UpdateProductRequest;
import com.meckeys.ecommerce.dto.response.CategoryResponse;
import com.meckeys.ecommerce.dto.response.PageResponse;
import com.meckeys.ecommerce.dto.response.ProductResponse;
import com.meckeys.ecommerce.exception.DuplicateResourceException;
import com.meckeys.ecommerce.exception.ResourceNotFoundException;
import com.meckeys.ecommerce.generated.tables.pojos.Categories;
import com.meckeys.ecommerce.generated.tables.pojos.Products;
import com.meckeys.ecommerce.mapper.CategoryMapper;
import com.meckeys.ecommerce.mapper.ProductMapper;
import com.meckeys.ecommerce.repository.CategoryRepository;
import com.meckeys.ecommerce.repository.ProductCategoryRepository;
import com.meckeys.ecommerce.repository.ProductRepository;
import com.meckeys.ecommerce.repository.ProductSearchRepository;
import com.meckeys.ecommerce.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductSearchRepository productSearchRepository;
    private final ProductCategoryRepository productCategoryRepository;
    private final CategoryRepository categoryRepository;

    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;

    @Override
    @Transactional
    public ProductResponse create(CreateProductRequest request) {

        if (productRepository.existsBySku(request.getSku())) {
            throw new DuplicateResourceException("SKU already exists.");
        }

        if (categoryRepository.countByIds(request.getCategoryIds())
                != request.getCategoryIds().size()) {

            throw new ResourceNotFoundException(
                    "One or more categories do not exist.");
        }

        Products product = productMapper.toPojo(request);

        Products savedProduct = productRepository.save(product);

        productCategoryRepository.saveCategories(
                savedProduct.getId(),
                request.getCategoryIds()
        );

        savedProduct = productRepository.findById(savedProduct.getId())
                .orElseThrow();

        return buildProductResponse(savedProduct);
    }
    @Override
    public PageResponse<ProductResponse> search(ProductSearchRequest request) {

        PageResponse<Products> page =
                productSearchRepository.search(request);

        List<ProductResponse> responses =
                buildProductResponses(page.getContent());

        return PageResponse.<ProductResponse>builder()
                .content(responses)
                .page(page.getPage())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }

    @Override
    public ProductResponse getById(Long id) {

        Products product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found."));

        return buildProductResponse(product);
    }

    @Override
    public List<ProductResponse> getAll() {

        return buildProductResponses(
                productRepository.findAll()
        );
    }

    @Override
    @Transactional
    public ProductResponse update(Long id,
                                  UpdateProductRequest request) {

        Products product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found."));

        productRepository.findBySku(request.getSku())
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new DuplicateResourceException("SKU already exists.");
                    }
                });

        if (categoryRepository.countByIds(request.getCategoryIds())
                != request.getCategoryIds().size()) {

            throw new ResourceNotFoundException(
                    "One or more categories do not exist.");
        }

        productMapper.updateEntity(request, product);

        Products updatedProduct = productRepository.save(product);

        productCategoryRepository.replaceCategories(
                updatedProduct.getId(),
                request.getCategoryIds()
        );

        updatedProduct = productRepository.findById(updatedProduct.getId())
                .orElseThrow();

        return buildProductResponse(updatedProduct);
    }

    @Override
    @Transactional
    public void delete(Long id) {

        productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found."));

        productCategoryRepository.deleteByProductId(id);

        productRepository.deleteById(id);
    }

    private ProductResponse buildProductResponse(Products product) {

        List<Long> categoryIds =
                productCategoryRepository.findCategoryIds(product.getId());

        List<CategoryResponse> categoryResponses =
                categoryRepository.findAllByIds(categoryIds)
                        .stream()
                        .map(categoryMapper::toResponse)
                        .toList();

        return productMapper.toResponse(product, categoryResponses);
    }
    private List<ProductResponse> buildProductResponses(List<Products> products) {

        if (products.isEmpty()) {
            return List.of();
        }

        List<Long> productIds = products.stream()
                .map(Products::getId)
                .toList();

        Map<Long, List<Long>> productCategoryMap =
                productCategoryRepository.findCategoryIdsByProductIds(productIds);

        Set<Long> categoryIds = productCategoryMap.values()
                .stream()
                .flatMap(List::stream)
                .collect(Collectors.toSet());

        Map<Long, CategoryResponse> categories =
                categoryRepository.findAllByIds(new ArrayList<>(categoryIds))
                        .stream()
                        .map(categoryMapper::toResponse)
                        .collect(Collectors.toMap(
                                CategoryResponse::getId,
                                Function.identity()
                        ));

        return products.stream()
                .map(product -> {

                    List<CategoryResponse> productCategories =
                            productCategoryMap
                                    .getOrDefault(product.getId(), List.of())
                                    .stream()
                                    .map(categories::get)
                                    .toList();

                    return productMapper.toResponse(
                            product,
                            productCategories
                    );
                })
                .toList();
    }
}