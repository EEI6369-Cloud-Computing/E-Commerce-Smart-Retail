package com.smart_retail.auth_service.service;

import com.smart_retail.auth_service.dto.Dtos.AuthResponse;
import com.smart_retail.auth_service.dto.Dtos.LoginRequest;
import com.smart_retail.auth_service.dto.Dtos.RegisterRequest;
import com.smart_retail.auth_service.dto.Dtos.UserResponse;
import com.smart_retail.auth_service.exception.ApiException;
import com.smart_retail.auth_service.model.Role;
import com.smart_retail.auth_service.model.User;
import com.smart_retail.auth_service.model.UserStatus;
import com.smart_retail.auth_service.repository.UserRepository;
import com.smart_retail.auth_service.security.AuthUser;
import com.smart_retail.auth_service.security.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public AuthResponse register(RegisterRequest r) {
        String email = r.email().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "This email is already registered");
        }
        User u = new User();
        u.setFullName(r.fullName().trim());
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(r.password()));
        u.setRole(Role.CUSTOMER);              // always CUSTOMER, whatever the caller sends
        u.setStatus(UserStatus.ACTIVE);
        u.setCreatedAt(LocalDateTime.now());
        users.save(u);
        return new AuthResponse(jwt.generate(u), UserResponse.from(u));
    }

    public AuthResponse login(LoginRequest r) {
        User u = users.findByEmail(r.email().trim().toLowerCase())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Wrong email or password"));
        if (!encoder.matches(r.password(), u.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Wrong email or password");
        }
        if (u.getStatus() != UserStatus.ACTIVE) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This account is disabled. Please contact support.");
        }
        return new AuthResponse(jwt.generate(u), UserResponse.from(u));
    }

    // Reads the token, then re-checks the user in the database (so a disabled user is stopped here at once).
    public User currentUser(HttpServletRequest request) {
        AuthUser a = jwt.requireLogin(request);
        User u = users.findById(a.id())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Account no longer exists"));
        if (u.getStatus() != UserStatus.ACTIVE) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This account is disabled");
        }
        return u;
    }

    public User requireAdmin(HttpServletRequest request) {
        User u = currentUser(request);
        if (u.getRole() != Role.SUPER_ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Super Admin access only");
        }
        return u;
    }
}
