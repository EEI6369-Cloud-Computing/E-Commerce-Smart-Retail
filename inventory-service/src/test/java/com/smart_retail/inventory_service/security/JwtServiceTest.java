
package com.smart_retail.inventory_service.security;

import com.smart_retail.inventory_service.exception.ApiException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRET =
            "test-secret-key-for-inventory-service-123456789";

    private JwtService jwtService;
    private SecretKey key;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(SECRET);
        key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
    }

    private String generateToken(String subject, String email, String role) {
        return Jwts.builder()
                .subject(subject)
                .claim("email", email)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(key)
                .compact();
    }

    private MockHttpServletRequest requestWithToken(String token) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);
        return request;
    }

    @Test
    void requireLoginReturnsUserForValidToken() {
        String token = generateToken("1", "admin@example.com", "SUPER_ADMIN");
        HttpServletRequest request = requestWithToken(token);

        AuthUser user = jwtService.requireLogin(request);

        assertEquals(1L, user.id());
        assertEquals("admin@example.com", user.email());
        assertEquals("SUPER_ADMIN", user.role());
    }

    @Test
    void requireLoginRejectsMissingAuthorizationHeader() {
        HttpServletRequest request = new MockHttpServletRequest();

        assertThrows(
                ApiException.class,
                () -> jwtService.requireLogin(request)
        );
    }

    @Test
    void requireLoginRejectsInvalidAuthorizationPrefix() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Basic abc123");

        assertThrows(
                ApiException.class,
                () -> jwtService.requireLogin(request)
        );
    }

    @Test
    void requireLoginRejectsMalformedToken() {
        HttpServletRequest request = requestWithToken("invalid.jwt.token");

        assertThrows(
                ApiException.class,
                () -> jwtService.requireLogin(request)
        );
    }

    @Test
    void requireLoginRejectsExpiredToken() {
        String token = Jwts.builder()
                .subject("1")
                .claim("email", "admin@example.com")
                .claim("role", "SUPER_ADMIN")
                .issuedAt(new Date(System.currentTimeMillis() - 7200000))
                .expiration(new Date(System.currentTimeMillis() - 3600000))
                .signWith(key)
                .compact();

        HttpServletRequest request = requestWithToken(token);

        assertThrows(
                ApiException.class,
                () -> jwtService.requireLogin(request)
        );
    }

    @Test
    void requireLoginRejectsInvalidSubject() {
        String token = generateToken("invalid-id", "admin@example.com", "SUPER_ADMIN");
        HttpServletRequest request = requestWithToken(token);

        assertThrows(
                ApiException.class,
                () -> jwtService.requireLogin(request)
        );
    }

    @Test
    void requireAdminReturnsUserForSuperAdmin() {
        String token = generateToken("1", "admin@example.com", "SUPER_ADMIN");
        HttpServletRequest request = requestWithToken(token);

        AuthUser user = jwtService.requireAdmin(request);

        assertEquals(1L, user.id());
        assertEquals("SUPER_ADMIN", user.role());
    }

    @Test
    void requireAdminRejectsNormalUser() {
        String token = generateToken("2", "user@example.com", "CUSTOMER");
        HttpServletRequest request = requestWithToken(token);

        assertThrows(
                ApiException.class,
                () -> jwtService.requireAdmin(request)
        );
    }

    @Test
    void requireAdminRejectsMissingToken() {
        HttpServletRequest request = new MockHttpServletRequest();

        assertThrows(
                ApiException.class,
                () -> jwtService.requireAdmin(request)
        );
    }
}
