package com.meckeys.ecommerce.controller;

import com.meckeys.ecommerce.dto.request.CreateProductRequest;
import com.meckeys.ecommerce.dto.request.ProductSearchRequest;
import com.meckeys.ecommerce.dto.request.UpdateProductRequest;
import com.meckeys.ecommerce.dto.response.PageResponse;
import com.meckeys.ecommerce.dto.response.ProductResponse;
import com.meckeys.ecommerce.service.ProductService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@SecurityRequirement(name = "Bearer Authentication")
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Validated
public class ProductController {

    private final ProductService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(
            @Valid @RequestBody CreateProductRequest request) {

        return service.create(request);
    }

    @GetMapping("/{id}")
    public ProductResponse getById(@PathVariable Long id) {

        return service.getById(id);
    }

    @GetMapping
    public List<ProductResponse> getAll() {

        return service.getAll();
    }

    @PutMapping("/{id}")
    public ProductResponse update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateProductRequest request) {

        return service.update(id, request);
    }

    @GetMapping("/search")
    public PageResponse<ProductResponse> search(
            @Valid @ModelAttribute ProductSearchRequest request) {

        return service.search(request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {

        service.delete(id);
    }
}