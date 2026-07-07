package com.meckeys.ecommerce.repository;

import com.meckeys.ecommerce.generated.tables.pojos.Categories;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

import static com.meckeys.ecommerce.generated.Tables.CATEGORIES;

@Repository
@RequiredArgsConstructor
public class CategoryRepository {

    private final DSLContext dsl;

    public Categories save(Categories category) {

        var record = dsl.newRecord(CATEGORIES, category);

        if (category.getId() == null) {
            record.store();
        } else {
            record.update();
        }

        return record.into(Categories.class);
    }

    public Optional<Categories> findById(Long id) {

        return dsl.selectFrom(CATEGORIES)
                .where(CATEGORIES.ID.eq(id))
                .fetchOptionalInto(Categories.class);
    }

    public Optional<Categories> findByName(String name) {

        return dsl.selectFrom(CATEGORIES)
                .where(CATEGORIES.NAME.equalIgnoreCase(name))
                .fetchOptionalInto(Categories.class);
    }

    public boolean existsByName(String name) {

        return dsl.fetchExists(
                dsl.selectFrom(CATEGORIES)
                        .where(CATEGORIES.NAME.equalIgnoreCase(name))
        );
    }

    public List<Categories> findAll() {

        return dsl.selectFrom(CATEGORIES)
                .orderBy(CATEGORIES.NAME.asc())
                .fetchInto(Categories.class);
    }

    public void deleteById(Long id) {

        dsl.deleteFrom(CATEGORIES)
                .where(CATEGORIES.ID.eq(id))
                .execute();
    }

    public List<Categories> findAllByIds(List<Long> ids) {

        if (ids == null || ids.isEmpty()) {
            return List.of();
        }

        return dsl.selectFrom(CATEGORIES)
                .where(CATEGORIES.ID.in(ids))
                .orderBy(CATEGORIES.NAME.asc())
                .fetchInto(Categories.class);
    }
    public long countByIds(List<Long> ids) {

        if (ids == null || ids.isEmpty()) {
            return 0;
        }

        return dsl.selectCount()
                .from(CATEGORIES)
                .where(CATEGORIES.ID.in(ids))
                .fetchOne(0, long.class);
    }
}