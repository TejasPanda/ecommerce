package com.meckeys.ecommerce.repository;

import com.meckeys.ecommerce.enums.Role;
import com.meckeys.ecommerce.exception.ResourceNotFoundException;
import com.meckeys.ecommerce.generated.tables.pojos.Roles;
import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

import static com.meckeys.ecommerce.generated.Tables.ROLES;

@Repository
@RequiredArgsConstructor
public class RoleRepository {

    private final DSLContext dsl;

    public Optional<Roles> findById(Long id) {

        return dsl.selectFrom(ROLES)
                .where(ROLES.ID.eq(id))
                .fetchOptionalInto(Roles.class);
    }

    public Optional<Roles> findByName(Role role) {

        return dsl.selectFrom(ROLES)
                .where(ROLES.NAME.eq(role.name()))
                .fetchOptionalInto(Roles.class);
    }

    public List<Roles> findAll() {

        return dsl.selectFrom(ROLES)
                .orderBy(ROLES.NAME.asc())
                .fetchInto(Roles.class);
    }
    public Roles findByNameOrThrow(Role role) {

        return findByName(role)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Role not found."));
    }
    public Roles findByIdOrThrow(Long id) {

        return findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Role not found."));
    }
}