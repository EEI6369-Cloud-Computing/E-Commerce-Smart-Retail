package com.smart_retail.auth_service.service;

import com.smart_retail.auth_service.dto.Dtos.AuthResponse;
import com.smart_retail.auth_service.dto.Dtos.LoginRequest;
import com.smart_retail.auth_service.dto.Dtos.RegisterRequest;
import com.smart_retail.auth_service.exception.ApiException;
import com.smart_retail.auth_service.model.Role;
import com.smart_retail.auth_service.model.User;
import com.smart_retail.auth_service.model.UserStatus;
import com.smart_retail.auth_service.repository.UserRepository;
import com.smart_retail.auth_service.security.AuthUser;
import com.smart_retail.auth_service.security.JwtService;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository users;

    @Mock
    private PasswordEncoder encoder;

    @Mock
    private JwtService jwt;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private AuthService authService;

    private User customer;
    private User admin;

    @BeforeEach
    void setUp() {

        customer = new User();
        customer.setId(1L);
        customer.setFullName("Test Customer");
        customer.setEmail("customer@example.com");
        customer.setPasswordHash("hashed-password");
        customer.setRole(Role.CUSTOMER);
        customer.setStatus(UserStatus.ACTIVE);

        admin = new User();
        admin.setId(2L);
        admin.setFullName("Test Admin");
        admin.setEmail("admin@example.com");
        admin.setPasswordHash("hashed-admin-password");
        admin.setRole(Role.SUPER_ADMIN);
        admin.setStatus(UserStatus.ACTIVE);
    }

    // 1. Successful customer registration

    @Test
    void registerSuccessfully() {

        RegisterRequest registration = new RegisterRequest(
                "  Test Customer  ",
                "  CUSTOMER@EXAMPLE.COM  ",
                "Password123"
        );

        when(users.existsByEmail("customer@example.com"))
                .thenReturn(false);

        when(encoder.encode("Password123"))
                .thenReturn("hashed-password");

        when(users.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User savedUser = invocation.getArgument(0);
                    savedUser.setId(1L);
                    return savedUser;
                });

        when(jwt.generate(any(User.class)))
                .thenReturn("test-token");

        AuthResponse response = authService.register(registration);

        assertNotNull(response);
        assertEquals("test-token", response.token());
        assertEquals(1L, response.user().id());
        assertEquals("Test Customer", response.user().fullName());
        assertEquals("customer@example.com", response.user().email());
        assertEquals(Role.CUSTOMER, response.user().role());
        assertEquals(UserStatus.ACTIVE, response.user().status());

        ArgumentCaptor<User> captor =
                ArgumentCaptor.forClass(User.class);

        verify(users).save(captor.capture());

        User savedUser = captor.getValue();

        assertEquals("hashed-password", savedUser.getPasswordHash());
        assertNotEquals("Password123", savedUser.getPasswordHash());
        assertEquals(Role.CUSTOMER, savedUser.getRole());
        assertEquals(UserStatus.ACTIVE, savedUser.getStatus());
        assertNotNull(savedUser.getCreatedAt());

        verify(encoder).encode("Password123");
        verify(jwt).generate(savedUser);
    }

    // 2. Registration with an existing email

    @Test
    void registerWithDuplicateEmailThrowsException() {

        RegisterRequest registration = new RegisterRequest(
                "Test Customer",
                "customer@example.com",
                "Password123"
        );

        when(users.existsByEmail("customer@example.com"))
                .thenReturn(true);

        ApiException exception = assertThrows(
                ApiException.class,
                () -> authService.register(registration)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatus());
        assertEquals(
                "This email is already registered",
                exception.getMessage()
        );

        verify(users, never()).save(any(User.class));
        verifyNoInteractions(encoder, jwt);
    }

    // 3. Successful login

    @Test
    void loginSuccessfully() {

        LoginRequest login = new LoginRequest(
                "  CUSTOMER@EXAMPLE.COM  ",
                "Password123"
        );

        when(users.findByEmail("customer@example.com"))
                .thenReturn(Optional.of(customer));

        when(encoder.matches("Password123", "hashed-password"))
                .thenReturn(true);

        when(jwt.generate(customer))
                .thenReturn("login-token");

        AuthResponse response = authService.login(login);

        assertNotNull(response);
        assertEquals("login-token", response.token());
        assertEquals(1L, response.user().id());
        assertEquals("customer@example.com", response.user().email());
        assertEquals(Role.CUSTOMER, response.user().role());
        assertEquals(UserStatus.ACTIVE, response.user().status());

        verify(jwt).generate(customer);
    }

    // 4. Login with an unknown email

    @Test
    void loginWithUnknownEmailThrowsException() {

        LoginRequest login = new LoginRequest(
                "unknown@example.com",
                "Password123"
        );

        when(users.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        ApiException exception = assertThrows(
                ApiException.class,
                () -> authService.login(login)
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatus());
        assertEquals(
                "Wrong email or password",
                exception.getMessage()
        );

        verifyNoInteractions(encoder, jwt);
    }

    // 5. Login with an incorrect password

    @Test
    void loginWithIncorrectPasswordThrowsException() {

        LoginRequest login = new LoginRequest(
                "customer@example.com",
                "WrongPassword"
        );

        when(users.findByEmail("customer@example.com"))
                .thenReturn(Optional.of(customer));

        when(encoder.matches("WrongPassword", "hashed-password"))
                .thenReturn(false);

        ApiException exception = assertThrows(
                ApiException.class,
                () -> authService.login(login)
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatus());
        assertEquals(
                "Wrong email or password",
                exception.getMessage()
        );

        verifyNoInteractions(jwt);
    }

    // 6. Login with a disabled account

    @Test
    void loginWithDisabledAccountThrowsException() {

        customer.setStatus(UserStatus.DISABLED);

        LoginRequest login = new LoginRequest(
                "customer@example.com",
                "Password123"
        );

        when(users.findByEmail("customer@example.com"))
                .thenReturn(Optional.of(customer));

        when(encoder.matches("Password123", "hashed-password"))
                .thenReturn(true);

        ApiException exception = assertThrows(
                ApiException.class,
                () -> authService.login(login)
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
        assertEquals(
                "This account is disabled. Please contact support.",
                exception.getMessage()
        );

        verifyNoInteractions(jwt);
    }

    // 7. Retrieve the authenticated user

    @Test
    void currentUserSuccessfully() {

        AuthUser authenticatedUser = new AuthUser(
                1L,
                "customer@example.com",
                "CUSTOMER"
        );

        when(jwt.requireLogin(request))
                .thenReturn(authenticatedUser);

        when(users.findById(1L))
                .thenReturn(Optional.of(customer));

        User result = authService.currentUser(request);

        assertNotNull(result);
        assertSame(customer, result);
        assertEquals(1L, result.getId());
        assertEquals(UserStatus.ACTIVE, result.getStatus());

        verify(jwt).requireLogin(request);
        verify(users).findById(1L);
    }

    // 8. Authenticated account no longer exists

    @Test
    void currentUserNotFoundThrowsException() {

        AuthUser authenticatedUser = new AuthUser(
                99L,
                "deleted@example.com",
                "CUSTOMER"
        );

        when(jwt.requireLogin(request))
                .thenReturn(authenticatedUser);

        when(users.findById(99L))
                .thenReturn(Optional.empty());

        ApiException exception = assertThrows(
                ApiException.class,
                () -> authService.currentUser(request)
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatus());
        assertEquals(
                "Account no longer exists",
                exception.getMessage()
        );
    }

    // 9. Authenticated account has been disabled

    @Test
    void currentUserDisabledThrowsException() {

        customer.setStatus(UserStatus.DISABLED);

        AuthUser authenticatedUser = new AuthUser(
                1L,
                "customer@example.com",
                "CUSTOMER"
        );

        when(jwt.requireLogin(request))
                .thenReturn(authenticatedUser);

        when(users.findById(1L))
                .thenReturn(Optional.of(customer));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> authService.currentUser(request)
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
        assertEquals(
                "This account is disabled",
                exception.getMessage()
        );
    }

    // 10. Allow Super Admin access

    @Test
    void requireAdminSuccessfully() {

        AuthUser authenticatedAdmin = new AuthUser(
                2L,
                "admin@example.com",
                "SUPER_ADMIN"
        );

        when(jwt.requireLogin(request))
                .thenReturn(authenticatedAdmin);

        when(users.findById(2L))
                .thenReturn(Optional.of(admin));

        User result = authService.requireAdmin(request);

        assertNotNull(result);
        assertSame(admin, result);
        assertEquals(Role.SUPER_ADMIN, result.getRole());
    }

    // 11. Reject customer access to administrator functionality

    @Test
    void requireAdminRejectsCustomer() {

        AuthUser authenticatedUser = new AuthUser(
                1L,
                "customer@example.com",
                "CUSTOMER"
        );

        when(jwt.requireLogin(request))
                .thenReturn(authenticatedUser);

        when(users.findById(1L))
                .thenReturn(Optional.of(customer));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> authService.requireAdmin(request)
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
        assertEquals(
                "Super Admin access only",
                exception.getMessage()
        );
    }
}
