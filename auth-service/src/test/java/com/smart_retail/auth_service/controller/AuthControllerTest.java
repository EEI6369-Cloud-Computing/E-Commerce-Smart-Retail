package com.smart_retail.auth_service.controller;

import com.smart_retail.auth_service.dto.Dtos.AuthResponse;
import com.smart_retail.auth_service.dto.Dtos.LoginRequest;
import com.smart_retail.auth_service.dto.Dtos.RegisterRequest;
import com.smart_retail.auth_service.dto.Dtos.UserResponse;
import com.smart_retail.auth_service.exception.ApiException;
import com.smart_retail.auth_service.model.Role;
import com.smart_retail.auth_service.model.User;
import com.smart_retail.auth_service.model.UserStatus;
import com.smart_retail.auth_service.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService auth;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private AuthController controller;

    private User customer;
    private UserResponse userResponse;

    @BeforeEach
    void setUp() {

        customer = new User();
        customer.setId(1L);
        customer.setFullName("Test Customer");
        customer.setEmail("customer@example.com");
        customer.setPhone("0771234567");
        customer.setRole(Role.CUSTOMER);
        customer.setStatus(UserStatus.ACTIVE);

        userResponse = UserResponse.from(customer);
    }

    // 1. Successful customer registration

    @Test
    void registerSuccessfully() {

        RegisterRequest registration = new RegisterRequest(
                "Test Customer",
                "customer@example.com",
                "Password123"
        );

        AuthResponse expected = new AuthResponse(
                "registration-token",
                userResponse
        );

        when(auth.register(registration))
                .thenReturn(expected);

        AuthResponse result =
                controller.register(registration);

        assertNotNull(result);
        assertSame(expected, result);
        assertEquals("registration-token", result.token());
        assertEquals(1L, result.user().id());
        assertEquals("Test Customer", result.user().fullName());
        assertEquals("customer@example.com", result.user().email());
        assertEquals(Role.CUSTOMER, result.user().role());
        assertEquals(UserStatus.ACTIVE, result.user().status());

        verify(auth).register(registration);
    }

    // 2. Registration with an existing email

    @Test
    void registerWithDuplicateEmailThrowsException() {

        RegisterRequest registration = new RegisterRequest(
                "Test Customer",
                "customer@example.com",
                "Password123"
        );

        when(auth.register(registration))
                .thenThrow(new ApiException(
                        HttpStatus.CONFLICT,
                        "This email is already registered"
                ));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> controller.register(registration)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatus());
        assertEquals(
                "This email is already registered",
                exception.getMessage()
        );

        verify(auth).register(registration);
    }

    // 3. Successful login

    @Test
    void loginSuccessfully() {

        LoginRequest login = new LoginRequest(
                "customer@example.com",
                "Password123"
        );

        AuthResponse expected = new AuthResponse(
                "login-token",
                userResponse
        );

        when(auth.login(login))
                .thenReturn(expected);

        AuthResponse result = controller.login(login);

        assertNotNull(result);
        assertSame(expected, result);
        assertEquals("login-token", result.token());
        assertEquals(1L, result.user().id());
        assertEquals("customer@example.com", result.user().email());
        assertEquals(Role.CUSTOMER, result.user().role());

        verify(auth).login(login);
    }

    // 4. Login with incorrect credentials

    @Test
    void loginWithIncorrectCredentialsThrowsException() {

        LoginRequest login = new LoginRequest(
                "customer@example.com",
                "WrongPassword"
        );

        when(auth.login(login))
                .thenThrow(new ApiException(
                        HttpStatus.UNAUTHORIZED,
                        "Wrong email or password"
                ));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> controller.login(login)
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatus());
        assertEquals(
                "Wrong email or password",
                exception.getMessage()
        );

        verify(auth).login(login);
    }

    // 5. Login with a disabled account

    @Test
    void loginWithDisabledAccountThrowsException() {

        LoginRequest login = new LoginRequest(
                "customer@example.com",
                "Password123"
        );

        when(auth.login(login))
                .thenThrow(new ApiException(
                        HttpStatus.FORBIDDEN,
                        "This account is disabled. Please contact support."
                ));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> controller.login(login)
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
        assertEquals(
                "This account is disabled. Please contact support.",
                exception.getMessage()
        );

        verify(auth).login(login);
    }

    // 6. Retrieve authenticated user details

    @Test
    void meReturnsAuthenticatedUser() {

        when(auth.currentUser(request))
                .thenReturn(customer);

        UserResponse result = controller.me(request);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Test Customer", result.fullName());
        assertEquals("customer@example.com", result.email());
        assertEquals("0771234567", result.phone());
        assertEquals(Role.CUSTOMER, result.role());
        assertEquals(UserStatus.ACTIVE, result.status());

        verify(auth).currentUser(request);
    }

    // 7. Reject request when the account no longer exists

    @Test
    void meRejectsInvalidAccount() {

        when(auth.currentUser(request))
                .thenThrow(new ApiException(
                        HttpStatus.UNAUTHORIZED,
                        "Account no longer exists"
                ));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> controller.me(request)
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatus());
        assertEquals(
                "Account no longer exists",
                exception.getMessage()
        );

        verify(auth).currentUser(request);
    }
}
