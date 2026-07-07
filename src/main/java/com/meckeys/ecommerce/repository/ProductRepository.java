package com.meckeys.ecommerce.repository;

import com.meckeys.ecommerce.exception.ResourceNotFoundException;
import com.meckeys.ecommerce.generated.tables.pojos.Products;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

import static com.meckeys.ecommerce.generated.Tables.PRODUCTS;

@Repository
@RequiredArgsConstructor
public class ProductRepository {

    private final DSLContext dsl;

    public Products save(Products product) {

        if (product.getId() == null) {

            var record = dsl.newRecord(PRODUCTS);

            record.from(product);
            record.store();

            return dsl.selectFrom(PRODUCTS)
                    .where(PRODUCTS.ID.eq(record.getId()))
                    .fetchOneInto(Products.class);
        }

        var record = dsl.fetchOne(PRODUCTS, PRODUCTS.ID.eq(product.getId()));

        if (record == null) {
            throw new IllegalArgumentException(
                    "Product not found with id: " + product.getId());
        }

        record.from(product);
        record.update();

        return dsl.selectFrom(PRODUCTS)
                .where(PRODUCTS.ID.eq(record.getId()))
                .fetchOneInto(Products.class);
    }

    public Optional<Products> findById(Long id) {

        return dsl.selectFrom(PRODUCTS)
                .where(PRODUCTS.ID.eq(id))
                .fetchOptionalInto(Products.class);
    }

    public Optional<Products> findBySku(String sku) {

        return dsl.selectFrom(PRODUCTS)
                .where(PRODUCTS.SKU.eq(sku))
                .fetchOptionalInto(Products.class);
    }

    public boolean existsBySku(String sku) {

        return dsl.fetchExists(
                dsl.selectFrom(PRODUCTS)
                        .where(PRODUCTS.SKU.eq(sku))
        );
    }

    public List<Products> findAll() {

        return dsl.selectFrom(PRODUCTS)
                .orderBy(PRODUCTS.NAME.asc())
                .fetchInto(Products.class);
    }

    public void deleteById(Long id) {

        dsl.deleteFrom(PRODUCTS)
                .where(PRODUCTS.ID.eq(id))
                .execute();
    }
    public Products findByIdOrThrow(Long id) {

        return findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found."));
    }
}