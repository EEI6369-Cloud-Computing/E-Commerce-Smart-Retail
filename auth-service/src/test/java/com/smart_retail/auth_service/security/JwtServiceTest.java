package com.smart_retail.auth_service.security;

import com.smart_retail.auth_service.exception.ApiException;
import com.smart_retail.auth_service.model.Role;
import com.smart_retail.auth_service.model.User;
import com.smart_retail.auth_service.model.UserStatus;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.HttpStatus;

import javax.crypto.SecretKey;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtServiceTest {

    private static final String SECRET =
            "test-secret-key-for-auth-service-unit-testing-123456789";

    private static final String DIFFERENT_SECRET =
            "different-secret-key-for-invalid-signature-testing-123456789";

    private JwtService jwtService;
    private HttpServletRequest request;
    private User customer;
    private User admin;
    private SecretKey key;

    @BeforeEach
    void setUp() {

        jwtService = new JwtService(SECRET, 120);

        request = mock(HttpServletRequest.class);

        key = Keys.hmacShaKeyFor(
                SECRET.getBytes(StandardCharsets.UTF_8)
        );

        customer = new User();
        customer.setId(1L);
        customer.setFullName("Test Customer");
        customer.setEmail("customer@example.com");
        customer.setRole(Role.CUSTOMER);
        customer.setStatus(UserStatus.ACTIVE);

        admin = new User();
        admin.setId(2L);
        admin.setFullName("Test Admin");
        admin.setEmail("admin@example.com");
        admin.setRole(Role.SUPER_ADMIN);
        admin.setStatus(UserStatus.ACTIVE);
    }

    // 1. Generate a valid customer JWT

    @Test
    void generateCustomerTokenSuccessfully() {

        String token = jwtService.generate(customer);

        assertNotNull(token);
        assertFalse(token.isBlank());

        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        assertEquals("1", claims.getSubject());

        assertEquals(
                "customer@example.com",
                claims.get("email", String.class)
        );

        assertEquals(
                "Test Customer",
                claims.get("name", String.class)
        );

        assertEquals(
                "CUSTOMER",
                claims.get("role", String.class)
        );

        assertNotNull(claims.getIssuedAt());
        assertNotNull(claims.getExpiration());

        assertTrue(
                claims.getExpiration().after(new Date())
        );

        assertEquals(
                120L * 60_000,
                claims.getExpiration().getTime()
                        - claims.getIssuedAt().getTime()
        );
    }

    // 2. Generate a valid Super Admin JWT

    @Test
    void generateAdminTokenSuccessfully() {

        String token = jwtService.generate(admin);

        assertNotNull(token);
        assertFalse(token.isBlank());

        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        assertEquals("2", claims.getSubject());

        assertEquals(
                "admin@example.com",
                claims.get("email", String.class)
        );

        assertEquals(
                "Test Admin",
                claims.get("name", String.class)
        );

        assertEquals(
                "SUPER_ADMIN",
                claims.get("role", String.class)
        );
    }

    // 3. Authenticate a valid JWT

    @Test
    void requireLoginWithValidToken() {

        String token = jwtService.generate(customer);

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer " + token);

        AuthUser result = jwtService.requireLogin(request);

        assertNotNull(result);
        assertEquals(1L, result.id());

        assertEquals(
                "customer@example.com",
                result.email()
        );

        assertEquals("CUSTOMER", result.role());

        verify(request).getHeader("Authorization");
    }

    // 4. Reject a missing Authorization header

    @Test
    void requireLoginWithMissingHeader() {

        when(request.getHeader("Authorization"))
                .thenReturn(null);

        ApiException exception = assertThrows(
                ApiException.class,
                () -> jwtService.requireLogin(request)
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exception.getStatus()
        );

        assertEquals(
                "Please log in first",
                exception.getMessage()
        );
    }

    // 5. Reject an incorrect Authorization format

    @Test
    void requireLoginWithIncorrectHeaderFormat() {

        when(request.getHeader("Authorization"))
                .thenReturn("Basic invalid-token");

        ApiException exception = assertThrows(
                ApiException.class,
                () -> jwtService.requireLogin(request)
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exception.getStatus()
        );

        assertEquals(
                "Please log in first",
                exception.getMessage()
        );
    }

    // 6. Reject an invalid JWT

    @Test
    void requireLoginWithInvalidToken() {

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer invalid-token");

        ApiException exception = assertThrows(
                ApiException.class,
                () -> jwtService.requireLogin(request)
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exception.getStatus()
        );

        assertEquals(
                "Your session is invalid or has expired",
                exception.getMessage()
        );
    }

    // 7. Reject an expired JWT

    @Test
    void requireLoginWithExpiredToken() {

        Date issuedAt = new Date(
                System.currentTimeMillis() - 120_000
        );

        Date expiration = new Date(
                System.currentTimeMillis() - 60_000
        );

        String expiredToken = Jwts.builder()
                .subject("1")
                .claim("email", "customer@example.com")
                .claim("name", "Test Customer")
                .claim("role", "CUSTOMER")
                .issuedAt(issuedAt)
                .expiration(expiration)
                .signWith(key)
                .compact();

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer " + expiredToken);

        ApiException exception = assertThrows(
                ApiException.class,
                () -> jwtService.requireLogin(request)
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exception.getStatus()
        );

        assertEquals(
                "Your session is invalid or has expired",
                exception.getMessage()
        );
    }

    // 8. Reject a JWT signed with a different secret

    @Test
    void requireLoginWithIncorrectSignature() {

        JwtService differentJwtService =
                new JwtService(DIFFERENT_SECRET, 120);

        String invalidToken =
                differentJwtService.generate(customer);

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer " + invalidToken);

        ApiException exception = assertThrows(
                ApiException.class,
                () -> jwtService.requireLogin(request)
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exception.getStatus()
        );

        assertEquals(
                "Your session is invalid or has expired",
                exception.getMessage()
        );
    }

    // 9. Reject a JWT containing an invalid user ID

    @Test
    void requireLoginWithInvalidUserId() {

        Date now = new Date();

        String invalidToken = Jwts.builder()
                .subject("invalid-user-id")
                .claim("email", "customer@example.com")
                .claim("name", "Test Customer")
                .claim("role", "CUSTOMER")
                .issuedAt(now)
                .expiration(
                        new Date(now.getTime() + 120_000)
                )
                .signWith(key)
                .compact();

        when(request.getHeader("Authorization"))
                .thenReturn("Bearer " + invalidToken);

        ApiException exception = assertThrows(
                ApiException.class,
                () -> jwtService.requireLogin(request)
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exception.getStatus()
        );

        assertEquals(
                "Your session is invalid or has expired",
                exception.getMessage()
        );
    }
}
