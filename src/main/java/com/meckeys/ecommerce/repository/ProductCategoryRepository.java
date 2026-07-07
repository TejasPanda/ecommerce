package com.meckeys.ecommerce.repository;

import com.meckeys.ecommerce.generated.tables.pojos.ProductCategories;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

import static com.meckeys.ecommerce.generated.Tables.PRODUCT_CATEGORIES;

@Repository
@RequiredArgsConstructor
public class ProductCategoryRepository {

    private final DSLContext dsl;

    public void saveCategories(Long productId, List<Long> categoryIds) {

        List<ProductCategories> mappings = categoryIds.stream()
                .map(categoryId -> {
                    ProductCategories mapping = new ProductCategories();
                    mapping.setProductId(productId);
                    mapping.setCategoryId(categoryId);
                    return mapping;
                })
                .toList();

        dsl.batchInsert(
                mappings.stream()
                        .map(mapping -> dsl.newRecord(PRODUCT_CATEGORIES, mapping))
                        .toList()
        ).execute();
    }
    public Map<Long, List<Long>> findCategoryIdsByProductIds(List<Long> productIds) {

        if (productIds == null || productIds.isEmpty()) {
            return Map.of();
        }

        return dsl.selectFrom(PRODUCT_CATEGORIES)
                .where(PRODUCT_CATEGORIES.PRODUCT_ID.in(productIds))
                .fetchGroups(
                        record -> record.getProductId(),
                        record -> record.getCategoryId()
                );
    }

    public List<Long> findCategoryIds(Long productId) {

        return dsl.select(PRODUCT_CATEGORIES.CATEGORY_ID)
                .from(PRODUCT_CATEGORIES)
                .where(PRODUCT_CATEGORIES.PRODUCT_ID.eq(productId))
                .fetchInto(Long.class);
    }

    public void deleteByProductId(Long productId) {

        dsl.deleteFrom(PRODUCT_CATEGORIES)
                .where(PRODUCT_CATEGORIES.PRODUCT_ID.eq(productId))
                .execute();
    }
    public boolean existsByProductIdAndCategoryId(Long productId,
                                                  Long categoryId) {

        return dsl.fetchExists(
                dsl.selectFrom(PRODUCT_CATEGORIES)
                        .where(PRODUCT_CATEGORIES.PRODUCT_ID.eq(productId))
                        .and(PRODUCT_CATEGORIES.CATEGORY_ID.eq(categoryId))
        );
    }
    public void replaceCategories(Long productId,
                                  List<Long> categoryIds) {

        deleteByProductId(productId);
        saveCategories(productId, categoryIds);
    }
}