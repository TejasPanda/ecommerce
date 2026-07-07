package com.meckeys.ecommerce.service.impl;

import com.meckeys.ecommerce.dto.request.AddressRequest;
import com.meckeys.ecommerce.dto.request.AdminUpdateUserRequest;
import com.meckeys.ecommerce.dto.request.CreateUserRequest;
import com.meckeys.ecommerce.dto.request.UpdateUserRequest;
import com.meckeys.ecommerce.dto.response.AddressResponse;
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private AddressRepository addressRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private AddressMapper addressMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void create_WhenRequestIsValid_CreatesUserWithEncodedPasswordAndRole() {
        AddressRequest billingRequest = addressRequest("Billing line");
        AddressRequest shippingRequest = addressRequest("Shipping line");
        CreateUserRequest request = CreateUserRequest.builder()
                .firstName("Admin")
                .lastName("User")
                .email("admin@example.com")
                .phone("9999999999")
                .password("password123")
                .role(Role.ADMIN)
                .billingAddress(billingRequest)
                .shippingAddress(shippingRequest)
                .build();

        Addresses billingToInsert = address(1L, "Billing line");
        Addresses shippingToInsert = address(2L, "Shipping line");
        Addresses savedBilling = address(11L, "Billing line");
        Addresses savedShipping = address(12L, "Shipping line");
        Users mappedUser = user(null, "admin@example.com", "9999999999", null, null, null);
        Users savedUser = user(100L, "admin@example.com", "9999999999", 1L, 11L, 12L);
        Roles adminRole = role(1L, Role.ADMIN);
        UserResponse mappedResponse = UserResponse.builder()
                .id(100L)
                .email("admin@example.com")
                .phone("9999999999")
                .role(Role.ADMIN)
                .build();
        AddressResponse billingResponse = addressResponse(11L, "Billing line");
        AddressResponse shippingResponse = addressResponse(12L, "Shipping line");

        when(userRepository.existsByEmail("admin@example.com")).thenReturn(false);
        when(userRepository.existsByPhone("9999999999")).thenReturn(false);
        when(addressMapper.toPojo(billingRequest)).thenReturn(billingToInsert);
        when(addressMapper.toPojo(shippingRequest)).thenReturn(shippingToInsert);
        when(addressRepository.insert(billingToInsert)).thenReturn(savedBilling);
        when(addressRepository.insert(shippingToInsert)).thenReturn(savedShipping);
        when(userMapper.toPojo(request)).thenReturn(mappedUser);
        when(passwordEncoder.encode("password123")).thenReturn("encoded-password");
        when(roleRepository.findByNameOrThrow(Role.ADMIN)).thenReturn(adminRole);
        when(userRepository.insert(mappedUser)).thenReturn(savedUser);
        when(roleRepository.findByIdOrThrow(1L)).thenReturn(adminRole);
        when(userMapper.toResponse(savedUser, Role.ADMIN)).thenReturn(mappedResponse);
        when(addressRepository.findByIdOrThrow(11L)).thenReturn(savedBilling);
        when(addressRepository.findByIdOrThrow(12L)).thenReturn(savedShipping);
        when(addressMapper.toResponse(savedBilling)).thenReturn(billingResponse);
        when(addressMapper.toResponse(savedShipping)).thenReturn(shippingResponse);

        UserResponse response = userService.create(request);

        assertThat(response).isSameAs(mappedResponse);
        assertThat(response.getBillingAddress()).isSameAs(billingResponse);
        assertThat(response.getShippingAddress()).isSameAs(shippingResponse);
        assertThat(mappedUser.getPassword()).isEqualTo("encoded-password");
        assertThat(mappedUser.getBillingAddressId()).isEqualTo(11L);
        assertThat(mappedUser.getShippingAddressId()).isEqualTo(12L);
        assertThat(mappedUser.getRoleId()).isEqualTo(1L);
        verify(userRepository).insert(mappedUser);
    }

    @Test
    void create_WhenEmailAlreadyExists_ThrowsDuplicateResourceException() {
        CreateUserRequest request = CreateUserRequest.builder()
                .email("existing@example.com")
                .phone("9999999999")
                .build();

        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.create(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessage("Email already exists.");

        verify(userRepository).existsByEmail("existing@example.com");
        verify(userRepository, never()).existsByPhone("9999999999");
        verifyNoInteractions(addressRepository, roleRepository, userMapper, addressMapper, passwordEncoder);
    }

    @Test
    void create_WhenPhoneAlreadyExists_ThrowsDuplicateResourceException() {
        CreateUserRequest request = CreateUserRequest.builder()
                .email("new@example.com")
                .phone("9999999999")
                .build();

        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(userRepository.existsByPhone("9999999999")).thenReturn(true);

        assertThatThrownBy(() -> userService.create(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessage("Phone number already exists.");

        verify(userRepository).existsByEmail("new@example.com");
        verify(userRepository).existsByPhone("9999999999");
        verifyNoInteractions(addressRepository, roleRepository, userMapper, addressMapper, passwordEncoder);
    }

    @Test
    void updateCurrentUser_WhenRequestIsValid_UpdatesUserAndAddresses() {
        Long userId = 10L;
        AddressRequest billingRequest = addressRequest("New billing");
        AddressRequest shippingRequest = addressRequest("New shipping");
        UpdateUserRequest request = UpdateUserRequest.builder()
                .firstName("Jane")
                .lastName("Doe")
                .email("jane@example.com")
                .phone("8888888888")
                .billingAddress(billingRequest)
                .shippingAddress(shippingRequest)
                .build();

        Users existingUser = user(userId, "old@example.com", "9999999999", 2L, 21L, 22L);
        Users updatedUser = user(userId, "jane@example.com", "8888888888", 2L, 21L, 22L);
        Roles customerRole = role(2L, Role.CUSTOMER);
        Addresses billing = address(21L, "Old billing");
        Addresses shipping = address(22L, "Old shipping");
        UserResponse mappedResponse = UserResponse.builder().id(userId).role(Role.CUSTOMER).build();
        AddressResponse billingResponse = addressResponse(21L, "New billing");
        AddressResponse shippingResponse = addressResponse(22L, "New shipping");

        when(userRepository.findByIdOrThrow(userId)).thenReturn(existingUser);
        when(userRepository.existsByEmailExcludingId("jane@example.com", userId)).thenReturn(false);
        when(userRepository.existsByPhoneExcludingId("8888888888", userId)).thenReturn(false);
        when(addressRepository.findByIdOrThrow(21L)).thenReturn(billing);
        when(addressRepository.findByIdOrThrow(22L)).thenReturn(shipping);
        when(userRepository.update(existingUser)).thenReturn(updatedUser);
        when(roleRepository.findByIdOrThrow(2L)).thenReturn(customerRole);
        when(userMapper.toResponse(updatedUser, Role.CUSTOMER)).thenReturn(mappedResponse);
        when(addressMapper.toResponse(billing)).thenReturn(billingResponse);
        when(addressMapper.toResponse(shipping)).thenReturn(shippingResponse);

        UserResponse response = userService.updateCurrentUser(userId, request);

        assertThat(response).isSameAs(mappedResponse);
        assertThat(response.getBillingAddress()).isSameAs(billingResponse);
        assertThat(response.getShippingAddress()).isSameAs(shippingResponse);
        verify(userMapper).updateEntity(request, existingUser);
        verify(addressMapper).updateEntity(billingRequest, billing);
        verify(addressMapper).updateEntity(shippingRequest, shipping);
        verify(addressRepository).update(billing);
        verify(addressRepository).update(shipping);
        verify(userRepository).update(existingUser);
    }

    @Test
    void update_WhenAdminRequestIsValid_UpdatesUserAddressesAndRole() {
        Long userId = 10L;
        AddressRequest billingRequest = addressRequest("Admin billing");
        AddressRequest shippingRequest = addressRequest("Admin shipping");
        AdminUpdateUserRequest request = AdminUpdateUserRequest.builder()
                .firstName("Admin")
                .lastName("Edited")
                .email("admin-edited@example.com")
                .phone("7777777777")
                .role(Role.ADMIN)
                .billingAddress(billingRequest)
                .shippingAddress(shippingRequest)
                .build();

        Users existingUser = user(userId, "old@example.com", "9999999999", 2L, 31L, 32L);
        Users updatedUser = user(userId, "admin-edited@example.com", "7777777777", 1L, 31L, 32L);
        Roles adminRole = role(1L, Role.ADMIN);
        Addresses billing = address(31L, "Old billing");
        Addresses shipping = address(32L, "Old shipping");
        UserResponse mappedResponse = UserResponse.builder().id(userId).role(Role.ADMIN).build();
        AddressResponse billingResponse = addressResponse(31L, "Admin billing");
        AddressResponse shippingResponse = addressResponse(32L, "Admin shipping");

        when(userRepository.findByIdOrThrow(userId)).thenReturn(existingUser);
        when(userRepository.existsByEmailExcludingId("admin-edited@example.com", userId)).thenReturn(false);
        when(userRepository.existsByPhoneExcludingId("7777777777", userId)).thenReturn(false);
        when(addressRepository.findByIdOrThrow(31L)).thenReturn(billing);
        when(addressRepository.findByIdOrThrow(32L)).thenReturn(shipping);
        when(roleRepository.findByNameOrThrow(Role.ADMIN)).thenReturn(adminRole);
        when(userRepository.update(existingUser)).thenReturn(updatedUser);
        when(roleRepository.findByIdOrThrow(1L)).thenReturn(adminRole);
        when(userMapper.toResponse(updatedUser, Role.ADMIN)).thenReturn(mappedResponse);
        when(addressMapper.toResponse(billing)).thenReturn(billingResponse);
        when(addressMapper.toResponse(shipping)).thenReturn(shippingResponse);

        UserResponse response = userService.update(userId, request);

        assertThat(response).isSameAs(mappedResponse);
        assertThat(existingUser.getFirstName()).isEqualTo("Admin");
        assertThat(existingUser.getLastName()).isEqualTo("Edited");
        assertThat(existingUser.getEmail()).isEqualTo("admin-edited@example.com");
        assertThat(existingUser.getPhone()).isEqualTo("7777777777");
        assertThat(existingUser.getRoleId()).isEqualTo(1L);
        verify(addressMapper).updateEntity(billingRequest, billing);
        verify(addressMapper).updateEntity(shippingRequest, shipping);
        verify(userRepository).update(existingUser);
    }

    @Test
    void delete_WhenUserHasDifferentAddresses_DeletesUserAndAddresses() {
        Users user = user(10L, "user@example.com", "9999999999", 2L, 41L, 42L);
        when(userRepository.findByIdOrThrow(10L)).thenReturn(user);

        userService.delete(10L);

        verify(userRepository).deleteById(10L);
        verify(addressRepository).deleteById(41L);
        verify(addressRepository).deleteById(42L);
    }

    @Test
    void getById_WhenUserExists_ReturnsMappedResponse() {
        Users user = user(10L, "user@example.com", "9999999999", 2L, 51L, 52L);
        Roles customerRole = role(2L, Role.CUSTOMER);
        Addresses billing = address(51L, "Billing");
        Addresses shipping = address(52L, "Shipping");
        UserResponse mappedResponse = UserResponse.builder().id(10L).role(Role.CUSTOMER).build();
        AddressResponse billingResponse = addressResponse(51L, "Billing");
        AddressResponse shippingResponse = addressResponse(52L, "Shipping");

        when(userRepository.findByIdOrThrow(10L)).thenReturn(user);
        when(roleRepository.findByIdOrThrow(2L)).thenReturn(customerRole);
        when(userMapper.toResponse(user, Role.CUSTOMER)).thenReturn(mappedResponse);
        when(addressRepository.findByIdOrThrow(51L)).thenReturn(billing);
        when(addressRepository.findByIdOrThrow(52L)).thenReturn(shipping);
        when(addressMapper.toResponse(billing)).thenReturn(billingResponse);
        when(addressMapper.toResponse(shipping)).thenReturn(shippingResponse);

        UserResponse response = userService.getById(10L);

        assertThat(response).isSameAs(mappedResponse);
        assertThat(response.getBillingAddress()).isSameAs(billingResponse);
        assertThat(response.getShippingAddress()).isSameAs(shippingResponse);
        verify(userRepository).findByIdOrThrow(10L);
    }

    @Test
    void getAll_WhenUsersExist_ReturnsMappedResponses() {
        Users first = user(10L, "first@example.com", "1111111111", 2L, null, null);
        Users second = user(20L, "second@example.com", "2222222222", 1L, null, null);
        Roles customerRole = role(2L, Role.CUSTOMER);
        Roles adminRole = role(1L, Role.ADMIN);
        UserResponse firstResponse = UserResponse.builder().id(10L).role(Role.CUSTOMER).build();
        UserResponse secondResponse = UserResponse.builder().id(20L).role(Role.ADMIN).build();

        when(userRepository.findAll()).thenReturn(List.of(first, second));
        when(roleRepository.findByIdOrThrow(2L)).thenReturn(customerRole);
        when(roleRepository.findByIdOrThrow(1L)).thenReturn(adminRole);
        when(userMapper.toResponse(first, Role.CUSTOMER)).thenReturn(firstResponse);
        when(userMapper.toResponse(second, Role.ADMIN)).thenReturn(secondResponse);

        List<UserResponse> responses = userService.getAll();

        assertThat(responses).containsExactly(firstResponse, secondResponse);
        verify(userRepository).findAll();
    }

    private static AddressRequest addressRequest(String line1) {
        return AddressRequest.builder()
                .line1(line1)
                .city("Bhubaneswar")
                .state("Odisha")
                .country("India")
                .postalCode("751001")
                .build();
    }

    private static Addresses address(Long id, String line1) {
        Addresses address = new Addresses();
        address.setId(id);
        address.setLine1(line1);
        address.setCity("Bhubaneswar");
        address.setState("Odisha");
        address.setCountry("India");
        address.setPostalCode("751001");
        return address;
    }

    private static AddressResponse addressResponse(Long id, String line1) {
        return AddressResponse.builder()
                .id(id)
                .line1(line1)
                .city("Bhubaneswar")
                .state("Odisha")
                .country("India")
                .postalCode("751001")
                .build();
    }

    private static Roles role(Long id, Role role) {
        Roles roles = new Roles();
        roles.setId(id);
        roles.setName(role.name());
        return roles;
    }

    private static Users user(Long id,
                              String email,
                              String phone,
                              Long roleId,
                              Long billingAddressId,
                              Long shippingAddressId) {
        Users user = new Users();
        user.setId(id);
        user.setFirstName("First");
        user.setLastName("Last");
        user.setEmail(email);
        user.setPhone(phone);
        user.setRoleId(roleId);
        user.setBillingAddressId(billingAddressId);
        user.setShippingAddressId(shippingAddressId);
        return user;
    }
}
