package com.meckeys.ecommerce.repository;

import com.meckeys.ecommerce.exception.ResourceNotFoundException;
import com.meckeys.ecommerce.generated.tables.pojos.Users;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

import static com.meckeys.ecommerce.generated.Tables.USERS;

@Repository
@RequiredArgsConstructor
public class UserRepository {

    private final DSLContext dsl;

    public Users insert(Users user) {

        var record = dsl.newRecord(USERS);

        record.from(user);
        record.store();

        return dsl.selectFrom(USERS)
                .where(USERS.ID.eq(record.getId()))
                .fetchOneInto(Users.class);
    }

    public Users update(Users user) {

        var record = dsl.fetchOne(
                USERS,
                USERS.ID.eq(user.getId())
        );

        if (record == null) {
            throw new IllegalArgumentException(
                    "User not found with id: " + user.getId());
        }

        record.from(user);
        record.update();

        return dsl.selectFrom(USERS)
                .where(USERS.ID.eq(record.getId()))
                .fetchOneInto(Users.class);
    }

    public Optional<Users> findById(Long id) {

        return dsl.selectFrom(USERS)
                .where(USERS.ID.eq(id))
                .fetchOptionalInto(Users.class);
    }

    public Optional<Users> findByEmail(String email) {

        return dsl.selectFrom(USERS)
                .where(USERS.EMAIL.equalIgnoreCase(email))
                .fetchOptionalInto(Users.class);
    }

    public Optional<Users> findByPhone(String phone) {

        return dsl.selectFrom(USERS)
                .where(USERS.PHONE.eq(phone))
                .fetchOptionalInto(Users.class);
    }

    public boolean existsByEmail(String email) {

        return dsl.fetchExists(
                dsl.selectOne()
                        .from(USERS)
                        .where(USERS.EMAIL.equalIgnoreCase(email))
        );
    }

    public boolean existsByPhone(String phone) {

        return dsl.fetchExists(
                dsl.selectOne()
                        .from(USERS)
                        .where(USERS.PHONE.eq(phone))
        );
    }

    public boolean existsByEmailExcludingId(String email,
                                            Long id) {

        return dsl.fetchExists(
                dsl.selectOne()
                        .from(USERS)
                        .where(USERS.EMAIL.equalIgnoreCase(email))
                        .and(USERS.ID.ne(id))
        );
    }

    public boolean existsByPhoneExcludingId(String phone,
                                            Long id) {

        return dsl.fetchExists(
                dsl.selectOne()
                        .from(USERS)
                        .where(USERS.PHONE.eq(phone))
                        .and(USERS.ID.ne(id))
        );
    }

    public List<Users> findAll() {

        return dsl.selectFrom(USERS)
                .orderBy(
                        USERS.FIRST_NAME.asc(),
                        USERS.LAST_NAME.asc()
                )
                .fetchInto(Users.class);
    }

    public void deleteById(Long id) {

        dsl.deleteFrom(USERS)
                .where(USERS.ID.eq(id))
                .execute();
    }
    public Users findByIdOrThrow(Long id) {

        return findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found."));
    }
    public Users findByEmailOrThrow(String email) {

        return findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Invalid email or password."));
    }

}
