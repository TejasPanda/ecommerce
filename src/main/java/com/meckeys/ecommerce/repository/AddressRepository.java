package com.meckeys.ecommerce.repository;

import com.meckeys.ecommerce.exception.ResourceNotFoundException;
import com.meckeys.ecommerce.generated.tables.pojos.Addresses;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import java.util.Optional;

import static com.meckeys.ecommerce.generated.Tables.ADDRESSES;

@Repository
@RequiredArgsConstructor
public class AddressRepository {

    private final DSLContext dsl;

    public Addresses insert(Addresses address) {

        var record = dsl.newRecord(ADDRESSES);

        record.from(address);
        record.store();

        return dsl.selectFrom(ADDRESSES)
                .where(ADDRESSES.ID.eq(record.getId()))
                .fetchOneInto(Addresses.class);
    }

    public Addresses update(Addresses address) {

        var record = dsl.fetchOne(
                ADDRESSES,
                ADDRESSES.ID.eq(address.getId())
        );

        if (record == null) {
            throw new IllegalArgumentException(
                    "Address not found with id: " + address.getId());
        }

        record.from(address);
        record.update();

        return dsl.selectFrom(ADDRESSES)
                .where(ADDRESSES.ID.eq(record.getId()))
                .fetchOneInto(Addresses.class);
    }

    public Optional<Addresses> findById(Long id) {

        return dsl.selectFrom(ADDRESSES)
                .where(ADDRESSES.ID.eq(id))
                .fetchOptionalInto(Addresses.class);
    }

    public void deleteById(Long id) {

        dsl.deleteFrom(ADDRESSES)
                .where(ADDRESSES.ID.eq(id))
                .execute();
    }
    public Addresses findByIdOrThrow(Long id) {

        return findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Address not found."));
    }
}