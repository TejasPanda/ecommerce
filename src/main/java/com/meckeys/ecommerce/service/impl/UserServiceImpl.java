package com.meckeys.ecommerce.service.impl;

import com.meckeys.ecommerce.dto.request.AdminUpdateUserRequest;
import com.meckeys.ecommerce.dto.request.CreateUserRequest;
import com.meckeys.ecommerce.dto.request.RegisterRequest;
import com.meckeys.ecommerce.dto.request.UpdateUserRequest;
import com.meckeys.ecommerce.dto.response.UserResponse;
import com.meckeys.ecommerce.enums.Role;
import com.meckeys.ecommerce.exception.DuplicateResourceException;
import com.meckeys.ecommerce.generated.tables.pojos.Addresses;
import com.meckeys.ecommerce.generated.tables.pojos.Roles;
import com.meckeys.ecommerce.generated.tables.pojos.Users;
import com.meckeys.ecommerce.mapper.AddressMapper;
import com.meckeys.ecommerce.mapper.UserMapper;
import com.meckeys.ecommerce.repository.AddressRepository;
import com.meckeys.ecommerce.repository.RoleRepository;
import com.meckeys.ecommerce.repository.UserRepository;
import com.meckeys.ecommerce.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    private final RoleRepository roleRepository;

    private final AddressRepository addressRepository;

    private final UserMapper userMapper;

    private final AddressMapper addressMapper;

    private final PasswordEncoder passwordEncoder;

    private void validateEmail(String email) {

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException(
                    "Email already exists.");
        }
    }

    private void validatePhone(String phone) {

        if (userRepository.existsByPhone(phone)) {
            throw new DuplicateResourceException(
                    "Phone number already exists.");
        }
    }
    private Roles getRole(Role role) {

        return roleRepository.findByNameOrThrow(role);
    }
    private UserResponse buildResponse(Users user) {

        Roles dbRole = roleRepository.findByIdOrThrow(
                user.getRoleId());

        Role role = Role.valueOf(dbRole.getName());

        UserResponse response =
                userMapper.toResponse(user, role);

        if (user.getBillingAddressId() != null) {

            Addresses billing =
                    addressRepository.findByIdOrThrow(
                            user.getBillingAddressId());

            response.setBillingAddress(
                    addressMapper.toResponse(billing));
        }

        if (user.getShippingAddressId() != null) {

            Addresses shipping =
                    addressRepository.findByIdOrThrow(
                            user.getShippingAddressId());

            response.setShippingAddress(
                    addressMapper.toResponse(shipping));
        }

        return response;
    }
    @Override
    public UserResponse register(RegisterRequest request) {

        validateEmail(request.getEmail());
        validatePhone(request.getPhone());

        Addresses billingAddress =
                addressRepository.insert(
                        addressMapper.toPojo(
                                request.getBillingAddress()));

        Addresses shippingAddress =
                addressRepository.insert(
                        addressMapper.toPojo(
                                request.getShippingAddress()));

        Users user = userMapper.toPojo(request);

        user.setPassword(
                passwordEncoder.encode(
                        request.getPassword()));

        user.setBillingAddressId(
                billingAddress.getId());

        user.setShippingAddressId(
                shippingAddress.getId());

        user.setRoleId(
                getRole(Role.CUSTOMER).getId());

        user = userRepository.insert(user);

        return buildResponse(user);
    }
    @Override
    public UserResponse create(CreateUserRequest request) {

        validateEmail(request.getEmail());
        validatePhone(request.getPhone());

        Addresses billingAddress =
                addressRepository.insert(
                        addressMapper.toPojo(
                                request.getBillingAddress()));

        Addresses shippingAddress =
                addressRepository.insert(
                        addressMapper.toPojo(
                                request.getShippingAddress()));

        Users user = userMapper.toPojo(request);

        user.setPassword(
                passwordEncoder.encode(request.getPassword()));

        user.setBillingAddressId(billingAddress.getId());
        user.setShippingAddressId(shippingAddress.getId());

        user.setRoleId(
                getRole(request.getRole()).getId());

        user = userRepository.insert(user);

        return buildResponse(user);
    }
    @Override
    public UserResponse getById(Long id) {

        Users user = userRepository.findByIdOrThrow(id);

        return buildResponse(user);
    }
    @Override
    public List<UserResponse> getAll() {

        return userRepository.findAll()
                .stream()
                .map(this::buildResponse)
                .toList();
    }
    @Override
    public UserResponse updateCurrentUser(Long currentUserId,
                                          UpdateUserRequest request) {

        Users user =
                userRepository.findByIdOrThrow(currentUserId);

        if (userRepository.existsByEmailExcludingId(
                request.getEmail(),
                currentUserId)) {

            throw new DuplicateResourceException(
                    "Email already exists.");
        }

        if (userRepository.existsByPhoneExcludingId(
                request.getPhone(),
                currentUserId)) {

            throw new DuplicateResourceException(
                    "Phone already exists.");
        }

        userMapper.updateEntity(request, user);

        Addresses billing =
                addressRepository.findByIdOrThrow(
                        user.getBillingAddressId());

        addressMapper.updateEntity(
                request.getBillingAddress(),
                billing);

        addressRepository.update(billing);

        Addresses shipping =
                addressRepository.findByIdOrThrow(
                        user.getShippingAddressId());

        addressMapper.updateEntity(
                request.getShippingAddress(),
                shipping);

        addressRepository.update(shipping);

        user = userRepository.update(user);

        return buildResponse(user);
    }
    @Override
    public UserResponse update(Long id,
                               AdminUpdateUserRequest request) {

        Users user = userRepository.findByIdOrThrow(id);

        if (userRepository.existsByEmailExcludingId(
                request.getEmail(),
                id)) {

            throw new DuplicateResourceException(
                    "Email already exists.");
        }

        if (userRepository.existsByPhoneExcludingId(
                request.getPhone(),
                id)) {

            throw new DuplicateResourceException(
                    "Phone number already exists.");
        }

        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());

        Addresses billing =
                addressRepository.findByIdOrThrow(
                        user.getBillingAddressId());

        addressMapper.updateEntity(
                request.getBillingAddress(),
                billing);

        addressRepository.update(billing);

        Addresses shipping =
                addressRepository.findByIdOrThrow(
                        user.getShippingAddressId());

        addressMapper.updateEntity(
                request.getShippingAddress(),
                shipping);

        addressRepository.update(shipping);

        user.setRoleId(
                getRole(request.getRole()).getId());

        user = userRepository.update(user);

        return buildResponse(user);
    }
    @Override
    public void delete(Long id) {

        Users user = userRepository.findByIdOrThrow(id);

        Long billingId = user.getBillingAddressId();
        Long shippingId = user.getShippingAddressId();

        userRepository.deleteById(id);

        if (billingId != null) {
            addressRepository.deleteById(billingId);
        }

        if (shippingId != null
                && !shippingId.equals(billingId)) {

            addressRepository.deleteById(shippingId);
        }
    }

}