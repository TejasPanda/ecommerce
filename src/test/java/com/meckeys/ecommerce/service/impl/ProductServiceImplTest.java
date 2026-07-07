package com.meckeys.ecommerce.service.impl;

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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductSearchRepository productSearchRepository;

    @Mock
    private ProductCategoryRepository productCategoryRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductMapper productMapper;

    @Mock
    private CategoryMapper categoryMapper;

    @InjectMocks
    private ProductServiceImpl productService;

    @Test
    void create_WhenRequestIsValid_CreatesProductAndCategories() {
        CreateProductRequest request = CreateProductRequest.builder()
                .name("Keyboard")
                .price(new BigDecimal("7999.00"))
                .sku("8901234567890")
                .stockQuantity(25)
                .categoryIds(List.of(1L, 2L))
                .build();
        Products mappedProduct = product(null, "Keyboard", "8901234567890");
        Products savedProduct = product(10L, "Keyboard", "8901234567890");
        Products reloadedProduct = product(10L, "Keyboard", "8901234567890");
        Categories keyboard = category(1L, "Keyboard");
        Categories mouse = category(2L, "Mouse");
        CategoryResponse keyboardResponse = CategoryResponse.builder().id(1L).name("Keyboard").build();
        CategoryResponse mouseResponse = CategoryResponse.builder().id(2L).name("Mouse").build();
        ProductResponse expected = ProductResponse.builder().id(10L).name("Keyboard").build();

        when(productRepository.existsBySku("8901234567890")).thenReturn(false);
        when(categoryRepository.countByIds(List.of(1L, 2L))).thenReturn(2L);
        when(productMapper.toPojo(request)).thenReturn(mappedProduct);
        when(productRepository.save(mappedProduct)).thenReturn(savedProduct);
        when(productRepository.findById(10L)).thenReturn(Optional.of(reloadedProduct));
        when(productCategoryRepository.findCategoryIds(10L)).thenReturn(List.of(1L, 2L));
        when(categoryRepository.findAllByIds(List.of(1L, 2L))).thenReturn(List.of(keyboard, mouse));
        when(categoryMapper.toResponse(keyboard)).thenReturn(keyboardResponse);
        when(categoryMapper.toResponse(mouse)).thenReturn(mouseResponse);
        when(productMapper.toResponse(reloadedProduct, List.of(keyboardResponse, mouseResponse))).thenReturn(expected);

        ProductResponse response = productService.create(request);

        assertThat(response).isSameAs(expected);
        verify(productRepository).save(mappedProduct);
        verify(productCategoryRepository).saveCategories(10L, List.of(1L, 2L));
        verify(productMapper).toResponse(reloadedProduct, List.of(keyboardResponse, mouseResponse));
    }

    @Test
    void create_WhenSkuAlreadyExists_ThrowsDuplicateResourceException() {
        CreateProductRequest request = CreateProductRequest.builder()
                .sku("8901234567890")
                .categoryIds(List.of(1L))
                .build();

        when(productRepository.existsBySku("8901234567890")).thenReturn(true);

        assertThatThrownBy(() -> productService.create(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessage("SKU already exists.");

        verify(productRepository).existsBySku("8901234567890");
        verifyNoInteractions(productSearchRepository, productCategoryRepository, categoryRepository, productMapper, categoryMapper);
    }

    @Test
    void create_WhenAnyCategoryDoesNotExist_ThrowsResourceNotFoundException() {
        CreateProductRequest request = CreateProductRequest.builder()
                .sku("8901234567890")
                .categoryIds(List.of(1L, 99L))
                .build();

        when(productRepository.existsBySku("8901234567890")).thenReturn(false);
        when(categoryRepository.countByIds(List.of(1L, 99L))).thenReturn(1L);

        assertThatThrownBy(() -> productService.create(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("One or more categories do not exist.");

        verify(productRepository).existsBySku("8901234567890");
        verify(categoryRepository).countByIds(List.of(1L, 99L));
        verifyNoInteractions(productSearchRepository, productCategoryRepository, productMapper, categoryMapper);
    }

    @Test
    void update_WhenRequestIsValid_UpdatesProductAndReplacesCategories() {
        UpdateProductRequest request = UpdateProductRequest.builder()
                .name("Updated Keyboard")
                .price(new BigDecimal("8999.00"))
                .sku("8901234567891")
                .stockQuantity(30)
                .categoryIds(List.of(2L))
                .build();
        Products existingProduct = product(10L, "Keyboard", "8901234567890");
        Products updatedProduct = product(10L, "Updated Keyboard", "8901234567891");
        Products reloadedProduct = product(10L, "Updated Keyboard", "8901234567891");
        Categories category = category(2L, "Keyboard");
        CategoryResponse categoryResponse = CategoryResponse.builder().id(2L).name("Keyboard").build();
        ProductResponse expected = ProductResponse.builder().id(10L).name("Updated Keyboard").build();

        when(productRepository.findById(10L))
                .thenReturn(Optional.of(existingProduct))
                .thenReturn(Optional.of(updatedProduct));        when(productRepository.findBySku("8901234567891")).thenReturn(Optional.empty());
        when(categoryRepository.countByIds(List.of(2L))).thenReturn(1L);
        when(productRepository.save(existingProduct)).thenReturn(updatedProduct);
        when(productCategoryRepository.findCategoryIds(10L)).thenReturn(List.of(2L));
        when(categoryRepository.findAllByIds(List.of(2L))).thenReturn(List.of(category));
        when(categoryMapper.toResponse(category)).thenReturn(categoryResponse);
        when(productMapper.toResponse(reloadedProduct, List.of(categoryResponse))).thenReturn(expected);

        ProductResponse response = productService.update(10L, request);

        assertThat(response).isSameAs(expected);
        verify(productMapper).updateEntity(request, existingProduct);
        verify(productRepository).save(existingProduct);
        verify(productCategoryRepository).replaceCategories(10L, List.of(2L));
    }

    @Test
    void delete_WhenProductExists_DeletesProductAndCategoryMappings() {
        Products product = product(10L, "Keyboard", "8901234567890");
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));

        productService.delete(10L);

        verify(productCategoryRepository).deleteByProductId(10L);
        verify(productRepository).deleteById(10L);
    }

    @Test
    void getById_WhenProductExists_ReturnsMappedResponse() {
        Products product = product(10L, "Keyboard", "8901234567890");
        Categories category = category(1L, "Keyboard");
        CategoryResponse categoryResponse = CategoryResponse.builder().id(1L).name("Keyboard").build();
        ProductResponse expected = ProductResponse.builder().id(10L).name("Keyboard").build();

        when(productRepository.findById(10L)).thenReturn(Optional.of(product));
        when(productCategoryRepository.findCategoryIds(10L)).thenReturn(List.of(1L));
        when(categoryRepository.findAllByIds(List.of(1L))).thenReturn(List.of(category));
        when(categoryMapper.toResponse(category)).thenReturn(categoryResponse);
        when(productMapper.toResponse(product, List.of(categoryResponse))).thenReturn(expected);

        ProductResponse response = productService.getById(10L);

        assertThat(response).isSameAs(expected);
        verify(productRepository).findById(10L);
        verify(productMapper).toResponse(product, List.of(categoryResponse));
    }

    @Test
    void search_WhenRepositoryReturnsPage_MapsProductsAndPreservesPageMetadata() {
        ProductSearchRequest request = ProductSearchRequest.builder().page(1).size(2).build();
        Products keyboard = product(10L, "Keyboard", "8901234567890");
        Products mouse = product(20L, "Mouse", "8901234567891");
        PageResponse<Products> productPage = PageResponse.<Products>builder()
                .content(List.of(keyboard, mouse))
                .page(1)
                .size(2)
                .totalElements(5)
                .totalPages(3)
                .first(false)
                .last(false)
                .build();
        Categories keyboardCategory = category(1L, "Keyboard");
        Categories mouseCategory = category(2L, "Mouse");
        CategoryResponse keyboardCategoryResponse = CategoryResponse.builder().id(1L).name("Keyboard").build();
        CategoryResponse mouseCategoryResponse = CategoryResponse.builder().id(2L).name("Mouse").build();
        ProductResponse keyboardResponse = ProductResponse.builder().id(10L).name("Keyboard").build();
        ProductResponse mouseResponse = ProductResponse.builder().id(20L).name("Mouse").build();

        when(productSearchRepository.search(request)).thenReturn(productPage);
        when(productCategoryRepository.findCategoryIdsByProductIds(List.of(10L, 20L)))
                .thenReturn(Map.of(10L, List.of(1L), 20L, List.of(2L)));
        when(categoryRepository.findAllByIds(List.of(1L, 2L))).thenReturn(List.of(keyboardCategory, mouseCategory));
        when(categoryMapper.toResponse(keyboardCategory)).thenReturn(keyboardCategoryResponse);
        when(categoryMapper.toResponse(mouseCategory)).thenReturn(mouseCategoryResponse);
        when(productMapper.toResponse(keyboard, List.of(keyboardCategoryResponse))).thenReturn(keyboardResponse);
        when(productMapper.toResponse(mouse, List.of(mouseCategoryResponse))).thenReturn(mouseResponse);

        PageResponse<ProductResponse> response = productService.search(request);

        assertThat(response.getContent()).containsExactly(keyboardResponse, mouseResponse);
        assertThat(response.getPage()).isEqualTo(1);
        assertThat(response.getSize()).isEqualTo(2);
        assertThat(response.getTotalElements()).isEqualTo(5);
        assertThat(response.getTotalPages()).isEqualTo(3);
        assertThat(response.isFirst()).isFalse();
        assertThat(response.isLast()).isFalse();
        verify(productSearchRepository).search(request);
    }

    @Test
    void update_WhenDifferentProductAlreadyUsesSku_ThrowsDuplicateResourceException() {
        UpdateProductRequest request = UpdateProductRequest.builder()
                .sku("8901234567891")
                .categoryIds(List.of(1L))
                .build();
        Products existingProduct = product(10L, "Keyboard", "8901234567890");
        Products productWithSameSku = product(20L, "Mouse", "8901234567891");

        when(productRepository.findById(10L)).thenReturn(Optional.of(existingProduct));
        when(productRepository.findBySku("8901234567891")).thenReturn(Optional.of(productWithSameSku));

        assertThatThrownBy(() -> productService.update(10L, request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessage("SKU already exists.");

        verify(productRepository).findById(10L);
        verify(productRepository).findBySku("8901234567891");
        verify(categoryRepository, never()).countByIds(List.of(1L));
        verifyNoInteractions(productSearchRepository, productCategoryRepository, productMapper, categoryMapper);
    }

    private static Products product(Long id, String name, String sku) {
        Products product = new Products();
        product.setId(id);
        product.setName(name);
        product.setSku(sku);
        product.setPrice(new BigDecimal("7999.00"));
        product.setStockQuantity(25);
        product.setAverageRating(BigDecimal.ZERO);
        product.setReviewCount(0);
        return product;
    }

    private static Categories category(Long id, String name) {
        Categories category = new Categories();
        category.setId(id);
        category.setName(name);
        return category;
    }
}
