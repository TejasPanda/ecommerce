package com.meckeys.ecommerce.repository;

import com.meckeys.ecommerce.dto.request.ProductSearchRequest;
import com.meckeys.ecommerce.dto.response.PageResponse;
import com.meckeys.ecommerce.enums.ProductSortField;
import com.meckeys.ecommerce.enums.SortDirection;
import com.meckeys.ecommerce.generated.tables.pojos.Products;
import lombok.RequiredArgsConstructor;
import org.jooq.*;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Repository;

import java.util.List;

import static com.meckeys.ecommerce.generated.Tables.PRODUCTS;
import static com.meckeys.ecommerce.generated.Tables.PRODUCT_CATEGORIES;

@Repository
@RequiredArgsConstructor
public class ProductSearchRepository {

    private final DSLContext dsl;

    public PageResponse<Products> search(ProductSearchRequest request) {

        Condition condition = buildCondition(request);

        SortField<?> sortField = buildSortField(request);

        boolean filterByCategory =
                request.getCategoryIds() != null &&
                        !request.getCategoryIds().isEmpty();

        SelectJoinStep<?> query;
        if (request.getPage() < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative.");
        }

        if (request.getSize() <= 0) {
            throw new IllegalArgumentException(
                    "Page size must be greater than zero.");
        }

        if (filterByCategory) {
            query = dsl.selectDistinct(PRODUCTS.fields())
                    .from(PRODUCTS)
                    .join(PRODUCT_CATEGORIES)
                    .on(PRODUCTS.ID.eq(PRODUCT_CATEGORIES.PRODUCT_ID));
        } else {
            query = dsl.selectDistinct(PRODUCTS.fields())
                    .from(PRODUCTS);
        }

        if (filterByCategory) {
            condition = condition.and(
                    PRODUCT_CATEGORIES.CATEGORY_ID.in(request.getCategoryIds())
            );
        }

        long total = dsl.fetchCount(
                query.where(condition)
        );

        List<Products> products = query
                .where(condition)
                .orderBy(sortField)
                .limit(request.getSize())
                .offset(request.getPage() * request.getSize())
                .fetchInto(Products.class);

        return PageResponse.<Products>builder()
                .content(products)
                .page(request.getPage())
                .size(request.getSize())
                .totalElements(total)
                .totalPages((int) Math.ceil((double) total / request.getSize()))
                .first(request.getPage() == 0)
                .last((long) (request.getPage() + 1) * request.getSize() >= total)
                .build();
    }

    private Condition buildCondition(ProductSearchRequest request) {

        Condition condition = DSL.noCondition();

        if (request.getName() != null && !request.getName().isBlank()) {
            condition = condition.and(
                    PRODUCTS.NAME.containsIgnoreCase(request.getName())
            );
        }

        if (request.getMinPrice() != null) {
            condition = condition.and(
                    PRODUCTS.PRICE.ge(request.getMinPrice())
            );
        }

        if (request.getMaxPrice() != null) {
            condition = condition.and(
                    PRODUCTS.PRICE.le(request.getMaxPrice())
            );
        }

        if (request.getMinRating() != null) {
            condition = condition.and(
                    PRODUCTS.AVERAGE_RATING.ge(request.getMinRating())
            );
        }

        if (request.getMaxRating() != null) {
            condition = condition.and(
                    PRODUCTS.AVERAGE_RATING.le(request.getMaxRating())
            );
        }

        if (Boolean.TRUE.equals(request.getInStockOnly())) {
            condition = condition.and(
                    PRODUCTS.STOCK_QUANTITY.gt(0)
            );
        }

        return condition;
    }

    private SortField<?> buildSortField(ProductSearchRequest request) {

        ProductSortField sort = request.getSortBy();
        boolean asc = request.getSortDirection() == SortDirection.ASC;

        return switch (sort) {

            case NAME ->
                    asc ? PRODUCTS.NAME.asc() : PRODUCTS.NAME.desc();

            case PRICE ->
                    asc ? PRODUCTS.PRICE.asc() : PRODUCTS.PRICE.desc();

            case RATING ->
                    asc ? PRODUCTS.AVERAGE_RATING.asc()
                            : PRODUCTS.AVERAGE_RATING.desc();

            case REVIEW_COUNT ->
                    asc ? PRODUCTS.REVIEW_COUNT.asc()
                            : PRODUCTS.REVIEW_COUNT.desc();

            case CREATED_AT ->
                    asc ? PRODUCTS.CREATED_AT.asc()
                            : PRODUCTS.CREATED_AT.desc();
        };
    }
}