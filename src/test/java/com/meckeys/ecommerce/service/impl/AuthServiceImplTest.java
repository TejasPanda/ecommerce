package com.meckeys.ecommerce.service.impl;

import com.meckeys.ecommerce.auth.CustomUserDetails;
import com.meckeys.ecommerce.auth.JwtService;
import com.meckeys.ecommerce.dto.request.LoginRequest;
import com.meckeys.ecommerce.dto.request.RegisterRequest;
import com.meckeys.ecommerce.dto.response.LoginResponse;
import com.meckeys.ecommerce.dto.response.UserResponse;
import com.meckeys.ecommerce.enums.Role;
import com.meckeys.ecommerce.exception.DuplicateResourceException;
import com.meckeys.ecommerce.generated.tables.pojos.Users;
import com.meckeys.ecommerce.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserService userService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void login_WhenCredentialsAreValid_ReturnsBearerToken() {
        LoginRequest request = LoginRequest.builder()
                .email("customer@example.com")
                .password("password123")
                .build();
        CustomUserDetails userDetails = customerDetails();
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities());

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(jwtService.generateToken(userDetails)).thenReturn("jwt-token");

        LoginResponse response = authService.login(request);

        assertThat(response.getToken()).isEqualTo("jwt-token");
        assertThat(response.getTokenType()).isEqualTo("Bearer");

        ArgumentCaptor<UsernamePasswordAuthenticationToken> tokenCaptor =
                ArgumentCaptor.forClass(UsernamePasswordAuthenticationToken.class);
        verify(authenticationManager).authenticate(tokenCaptor.capture());
        assertThat(tokenCaptor.getValue().getPrincipal()).isEqualTo("customer@example.com");
        assertThat(tokenCaptor.getValue().getCredentials()).isEqualTo("password123");
        verify(jwtService).generateToken(userDetails);
        verifyNoInteractions(userService);
    }

    @Test
    void login_WhenCredentialsAreInvalid_PropagatesBadCredentialsException() {
        LoginRequest request = LoginRequest.builder()
                .email("customer@example.com")
                .password("wrong-password")
                .build();

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Invalid email or password."));

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Invalid email or password.");

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verifyNoInteractions(jwtService, userService);
    }

    @Test
    void register_WhenRequestIsValid_DelegatesToUserServiceAndReturnsCreatedUser() {
        RegisterRequest request = registerRequest("jane@example.com", "9999999999");
        UserResponse expected = UserResponse.builder()
                .id(1L)
                .firstName("Jane")
                .lastName("Doe")
                .email("jane@example.com")
                .phone("9999999999")
                .role(Role.CUSTOMER)
                .build();

        when(userService.register(request)).thenReturn(expected);

        UserResponse response = authService.register(request);

        assertThat(response).isSameAs(expected);
        verify(userService).register(request);
        verifyNoInteractions(authenticationManager, jwtService);
    }

    @Test
    void register_WhenEmailAlreadyExists_PropagatesDuplicateResourceException() {
        RegisterRequest request = registerRequest("existing@example.com", "9999999999");

        when(userService.register(request))
                .thenThrow(new DuplicateResourceException("Email already exists."));

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessage("Email already exists.");

        verify(userService).register(request);
        verifyNoInteractions(authenticationManager, jwtService);
    }

    @Test
    void register_WhenPhoneAlreadyExists_PropagatesDuplicateResourceException() {
        RegisterRequest request = registerRequest("new@example.com", "9999999999");

        when(userService.register(request))
                .thenThrow(new DuplicateResourceException("Phone number already exists."));

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessage("Phone number already exists.");

        verify(userService).register(request);
        verifyNoInteractions(authenticationManager, jwtService);
    }

    private static RegisterRequest registerRequest(String email, String phone) {
        RegisterRequest request = new RegisterRequest();
        request.setFirstName("Jane");
        request.setLastName("Doe");
        request.setEmail(email);
        request.setPhone(phone);
        request.setPassword("password123");
        return request;
    }

    private static CustomUserDetails customerDetails() {
        Users user = new Users();
        user.setId(10L);
        user.setEmail("customer@example.com");
        user.setPassword("encoded-password");
        return new CustomUserDetails(user, Role.CUSTOMER.name());
    }
}