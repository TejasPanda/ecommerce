package com.meckeys.ecommerce.repository;

import com.meckeys.ecommerce.generated.tables.pojos.Reviews;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static com.meckeys.ecommerce.generated.Tables.PRODUCTS;
import static com.meckeys.ecommerce.generated.Tables.REVIEWS;

@Repository
@RequiredArgsConstructor
public class ReviewRepository {

    private final DSLContext dsl;

    public Reviews insert(Reviews review) {

        var record = dsl.newRecord(REVIEWS);

        record.from(review);
        record.store();

        return dsl.selectFrom(REVIEWS)
                .where(REVIEWS.ID.eq(record.getId()))
                .fetchOneInto(Reviews.class);
    }

    public Reviews update(Reviews review) {

        var record = dsl.fetchOne(
                REVIEWS,
                REVIEWS.ID.eq(review.getId())
        );

        if (record == null) {
            throw new IllegalArgumentException(
                    "Review not found with id: " + review.getId());
        }

        record.from(review);
        record.update();

        return dsl.selectFrom(REVIEWS)
                .where(REVIEWS.ID.eq(record.getId()))
                .fetchOneInto(Reviews.class);
    }

    public Optional<Reviews> findById(Long id) {

        return dsl.selectFrom(REVIEWS)
                .where(REVIEWS.ID.eq(id))
                .fetchOptionalInto(Reviews.class);
    }

    public Optional<Reviews> findByIdAndUserId(Long reviewId,
                                               Long userId) {

        return dsl.selectFrom(REVIEWS)
                .where(REVIEWS.ID.eq(reviewId))
                .and(REVIEWS.USER_ID.eq(userId))
                .fetchOptionalInto(Reviews.class);
    }

    public Optional<Reviews> findByUserIdAndProductId(Long userId,
                                                      Long productId) {

        return dsl.selectFrom(REVIEWS)
                .where(REVIEWS.USER_ID.eq(userId))
                .and(REVIEWS.PRODUCT_ID.eq(productId))
                .fetchOptionalInto(Reviews.class);
    }

    public List<Reviews> findByProductId(Long productId) {

        return dsl.selectFrom(REVIEWS)
                .where(REVIEWS.PRODUCT_ID.eq(productId))
                .orderBy(REVIEWS.CREATED_AT.desc())
                .fetchInto(Reviews.class);
    }

    public void deleteById(Long id) {

        dsl.deleteFrom(REVIEWS)
                .where(REVIEWS.ID.eq(id))
                .execute();
    }

    public boolean existsByUserIdAndProductId(Long userId,
                                              Long productId) {

        return dsl.fetchExists(
                dsl.selectFrom(REVIEWS)
                        .where(REVIEWS.USER_ID.eq(userId))
                        .and(REVIEWS.PRODUCT_ID.eq(productId))
        );
    }
    public void updateRatingStatistics(Long productId) {

        dsl.update(PRODUCTS)
                .set(
                        PRODUCTS.AVERAGE_RATING,
                        DSL.select(
                                        DSL.coalesce(
                                                DSL.avg(REVIEWS.RATING.cast(BigDecimal.class)),
                                                BigDecimal.ZERO
                                        )
                                )
                                .from(REVIEWS)
                                .where(REVIEWS.PRODUCT_ID.eq(productId))
                )
                .set(
                        PRODUCTS.REVIEW_COUNT,
                        DSL.selectCount()
                                .from(REVIEWS)
                                .where(REVIEWS.PRODUCT_ID.eq(productId))
                )
                .where(PRODUCTS.ID.eq(productId))
                .execute();
    }
}