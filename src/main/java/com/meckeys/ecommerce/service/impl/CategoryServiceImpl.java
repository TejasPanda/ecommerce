package com.meckeys.ecommerce.service.impl;

import com.meckeys.ecommerce.dto.request.CreateCategoryRequest;
import com.meckeys.ecommerce.dto.request.UpdateCategoryRequest;
import com.meckeys.ecommerce.dto.response.CategoryResponse;
import com.meckeys.ecommerce.exception.DuplicateResourceException;
import com.meckeys.ecommerce.exception.ResourceNotFoundException;
import com.meckeys.ecommerce.generated.tables.pojos.Categories;
import com.meckeys.ecommerce.mapper.CategoryMapper;
import com.meckeys.ecommerce.repository.CategoryRepository;
import com.meckeys.ecommerce.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository repository;
    private final CategoryMapper mapper;

    @Override
    public CategoryResponse create(CreateCategoryRequest request) {

        if (repository.existsByName(request.getName())) {
            throw new DuplicateResourceException("Category already exists.");
        }

        Categories category = mapper.toPojo(request);

        return mapper.toResponse(repository.save(category));
    }

    @Override
    public CategoryResponse getById(Long id) {

        Categories category = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found."));

        return mapper.toResponse(category);
    }

    @Override
    public List<CategoryResponse> getAll() {

        return repository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    public CategoryResponse update(Long id, UpdateCategoryRequest request) {

        Categories category = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found."));

        Optional<Categories> existingCategory =
                repository.findByName(request.getName());

        if (existingCategory.isPresent()
                && !existingCategory.get().getId().equals(id)) {

            throw new DuplicateResourceException("Category already exists.");
        }

        mapper.updateEntity(request, category);

        return mapper.toResponse(repository.save(category));
    }

    @Override
    public void delete(Long id) {

        repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found."));

        repository.deleteById(id);
    }
}