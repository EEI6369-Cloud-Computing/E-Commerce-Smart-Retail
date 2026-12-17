package com.smart_retail.order_service.security;

import com.smart_retail.order_service.exception.ApiException;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.HttpStatus;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtServiceTest {

    private static final String SECRET =
            "test-secret-key-for-jwt-unit-testing-123456789";

    private JwtService jwtService;
    private HttpServletRequest request;

    @BeforeEach
    void setUp() {

        jwtService = new JwtService(SECRET);

        request = mock(HttpServletRequest.class);
    }

    // Helper method to generate test JWT tokens

    private String generateToken(
            String userId,
            String email,
            String role,
            Date expiration) {

        return Jwts.builder()
                .subject(userId)
                .claim("email", email)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(expiration)
                .signWith(Keys.hmacShaKeyFor(
                        SECRET.getBytes(StandardCharsets.UTF_8)))
                .compact();
    }

    private String validToken(String role) {

        return generateToken(
                "1",
                "customer@example.com",
                role,
                new Date(System.currentTimeMillis() + 3600000)
        );
    }

    // Test 1: Successfully authenticate a valid token

    @Test
    void requireLoginAcceptsValidToken() {

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer " + validToken("CUSTOMER"));

        AuthUser user = jwtService.requireLogin(request);

        assertEquals(1L, user.id());
        assertEquals("customer@example.com", user.email());
        assertEquals("CUSTOMER", user.role());
    }

    // Test 2: Reject missing authorization header

    @Test
    void requireLoginRejectsMissingHeader() {

        when(request.getHeader("Authorization"))
                .thenReturn(null);

        ApiException exception = assertThrows(
                ApiException.class,
                () -> jwtService.requireLogin(request)
        );

        assertEquals(HttpStatus.UNAUTHORIZED,
                exception.getStatus());

        assertEquals("Please log in first",
                exception.getMessage());
    }

    // Test 3: Reject incorrect authorization format

    @Test
    void requireLoginRejectsIncorrectHeaderFormat() {

        when(request.getHeader("Authorization"))
                .thenReturn("Basic invalid-token");

        ApiException exception = assertThrows(
                ApiException.class,
                () -> jwtService.requireLogin(request)
        );

        assertEquals(HttpStatus.UNAUTHORIZED,
                exception.getStatus());
    }

    // Test 4: Reject invalid JWT token

    @Test
    void requireLoginRejectsInvalidToken() {

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer invalid-token");

        ApiException exception = assertThrows(
                ApiException.class,
                () -> jwtService.requireLogin(request)
        );

        assertEquals(HttpStatus.UNAUTHORIZED,
                exception.getStatus());

        assertEquals(
                "Your session is invalid or has expired",
                exception.getMessage()
        );
    }

    // Test 5: Reject expired JWT token

    @Test
    void requireLoginRejectsExpiredToken() {

        String token = generateToken(
                "1",
                "customer@example.com",
                "CUSTOMER",
                new Date(System.currentTimeMillis() - 3600000)
        );

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer " + token);

        ApiException exception = assertThrows(
                ApiException.class,
                () -> jwtService.requireLogin(request)
        );

        assertEquals(HttpStatus.UNAUTHORIZED,
                exception.getStatus());
    }

    // Test 6: Reject token signed with a different key

    @Test
    void requireLoginRejectsIncorrectSignature() {

        String differentSecret =
                "different-secret-key-for-jwt-testing-987654321";

        String token = Jwts.builder()
                .subject("1")
                .claim("email", "customer@example.com")
                .claim("role", "CUSTOMER")
                .expiration(new Date(
                        System.currentTimeMillis() + 3600000))
                .signWith(Keys.hmacShaKeyFor(
                        differentSecret.getBytes(
                                StandardCharsets.UTF_8)))
                .compact();

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer " + token);

        ApiException exception = assertThrows(
                ApiException.class,
                () -> jwtService.requireLogin(request)
        );

        assertEquals(HttpStatus.UNAUTHORIZED,
                exception.getStatus());
    }

    // Test 7: Reject invalid user ID

    @Test
    void requireLoginRejectsInvalidUserId() {

        String token = generateToken(
                "invalid-id",
                "customer@example.com",
                "CUSTOMER",
                new Date(System.currentTimeMillis() + 3600000)
        );

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer " + token);

        ApiException exception = assertThrows(
                ApiException.class,
                () -> jwtService.requireLogin(request)
        );

        assertEquals(HttpStatus.UNAUTHORIZED,
                exception.getStatus());
    }

    // Test 8: Allow customer access

    @Test
    void requireCustomerAllowsCustomer() {

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer " + validToken("CUSTOMER"));

        AuthUser user = jwtService.requireCustomer(request);

        assertEquals("CUSTOMER", user.role());
    }

    // Test 9: Reject administrator from customer-only operation

    @Test
    void requireCustomerRejectsAdmin() {

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer " + validToken("SUPER_ADMIN"));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> jwtService.requireCustomer(request)
        );

        assertEquals(HttpStatus.FORBIDDEN,
                exception.getStatus());

        assertEquals("Customers only",
                exception.getMessage());
    }

    // Test 10: Allow administrator access

    @Test
    void requireAdminAllowsSuperAdmin() {

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer " + validToken("SUPER_ADMIN"));

        AuthUser user = jwtService.requireAdmin(request);

        assertEquals("SUPER_ADMIN", user.role());
    }

    // Test 11: Reject customer from administrator operation

    @Test
    void requireAdminRejectsCustomer() {

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer " + validToken("CUSTOMER"));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> jwtService.requireAdmin(request)
        );

        assertEquals(HttpStatus.FORBIDDEN,
                exception.getStatus());

        assertEquals("Super Admin access only",
                exception.getMessage());
    }
}
