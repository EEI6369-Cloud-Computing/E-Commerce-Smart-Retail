package com.smart_retail.order_service.security;

import com.smart_retail.order_service.exception.ApiException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Component
public class JwtService {

    private final SecretKey key;

    public JwtService(@Value("${jwt.secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public AuthUser requireLogin(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Please log in first");
        }
        try {
            Claims c = Jwts.parser().verifyWith(key).build()
                    .parseSignedClaims(header.substring(7)).getPayload();
            return new AuthUser(Long.valueOf(c.getSubject()), c.get("email", String.class), c.get("role", String.class));
        } catch (JwtException | IllegalArgumentException e) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Your session is invalid or has expired");
        }
    }

    public AuthUser requireCustomer(HttpServletRequest request) {
        AuthUser user = requireLogin(request);
        if (!"CUSTOMER".equals(user.role())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Customers only");
        }
        return user;
    }

    public AuthUser requireAdmin(HttpServletRequest request) {
        AuthUser user = requireLogin(request);
        if (!"SUPER_ADMIN".equals(user.role())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Super Admin access only");
        }
        return user;
    }
}
