package com.smart_retail.auth_service.config;

import com.smart_retail.auth_service.model.Role;
import com.smart_retail.auth_service.model.User;
import com.smart_retail.auth_service.model.UserStatus;
import com.smart_retail.auth_service.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DataSeederTest {

    @Mock
    private UserRepository users;

    @Mock
    private PasswordEncoder encoder;

    // 1. Do not create an admin when email is missing

    @Test
    void runWithMissingAdminEmail() {

        DataSeeder seeder = new DataSeeder(
                users,
                encoder,
                "",
                "TestPassword123"
        );

        assertDoesNotThrow(() -> seeder.run());

        verifyNoInteractions(users, encoder);
    }

    // 2. Do not create an admin when password is missing

    @Test
    void runWithMissingAdminPassword() {

        DataSeeder seeder = new DataSeeder(
                users,
                encoder,
                "admin@example.com",
                ""
        );

        assertDoesNotThrow(() -> seeder.run());

        verifyNoInteractions(users, encoder);
    }

    // 3. Do not create a duplicate administrator

    @Test
    void runWhenAdminAlreadyExists() {

        DataSeeder seeder = new DataSeeder(
                users,
                encoder,
                "admin@example.com",
                "TestPassword123"
        );

        when(users.existsByEmail("admin@example.com"))
                .thenReturn(true);

        assertDoesNotThrow(() -> seeder.run());

        verify(users).existsByEmail("admin@example.com");

        verify(users, never()).save(any(User.class));

        verifyNoInteractions(encoder);
    }

    // 4. Successfully create the first Super Admin

    @Test
    void runCreatesSuperAdminSuccessfully() {

        DataSeeder seeder = new DataSeeder(
                users,
                encoder,
                "  ADMIN@EXAMPLE.COM  ",
                "TestPassword123"
        );

        when(users.existsByEmail("admin@example.com"))
                .thenReturn(false);

        when(encoder.encode("TestPassword123"))
                .thenReturn("hashed-admin-password");

        LocalDateTime before = LocalDateTime.now();

        assertDoesNotThrow(() -> seeder.run());

        ArgumentCaptor<User> captor =
                ArgumentCaptor.forClass(User.class);

        verify(users).save(captor.capture());

        User savedAdmin = captor.getValue();

        assertNotNull(savedAdmin);

        assertEquals(
                "Super Admin",
                savedAdmin.getFullName()
        );

        assertEquals(
                "admin@example.com",
                savedAdmin.getEmail()
        );

        assertEquals(
                "hashed-admin-password",
                savedAdmin.getPasswordHash()
        );

        assertNotEquals(
                "TestPassword123",
                savedAdmin.getPasswordHash()
        );

        assertEquals(
                Role.SUPER_ADMIN,
                savedAdmin.getRole()
        );

        assertEquals(
                UserStatus.ACTIVE,
                savedAdmin.getStatus()
        );

        assertNotNull(savedAdmin.getCreatedAt());

        assertFalse(
                savedAdmin.getCreatedAt().isBefore(before)
        );

        assertFalse(
                savedAdmin.getCreatedAt()
                        .isAfter(LocalDateTime.now())
        );

        verify(users).existsByEmail("admin@example.com");

        verify(encoder).encode("TestPassword123");
    }
}
