package com.smart_retail.auth_service.config;

import com.smart_retail.auth_service.model.Role;
import com.smart_retail.auth_service.model.User;
import com.smart_retail.auth_service.model.UserStatus;
import com.smart_retail.auth_service.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

// Creates the first Super Admin from ADMIN_EMAIL / ADMIN_PASSWORD (only if that email does not exist yet).
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String adminEmail;
    private final String adminPassword;

    public DataSeeder(UserRepository users, PasswordEncoder encoder,
                      @Value("${admin.email:}") String adminEmail,
                      @Value("${admin.password:}") String adminPassword) {
        this.users = users;
        this.encoder = encoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        if (adminEmail.isBlank() || adminPassword.isBlank()) {
            log.warn("ADMIN_EMAIL / ADMIN_PASSWORD not set, no Super Admin was created");
            return;
        }
        String email = adminEmail.trim().toLowerCase();
        if (users.existsByEmail(email)) {
            return;
        }
        User admin = new User();
        admin.setFullName("Super Admin");
        admin.setEmail(email);
        admin.setPasswordHash(encoder.encode(adminPassword));
        admin.setRole(Role.SUPER_ADMIN);
        admin.setStatus(UserStatus.ACTIVE);
        admin.setCreatedAt(LocalDateTime.now());
        users.save(admin);
        log.info("Super Admin created: {}", email);
    }
}
