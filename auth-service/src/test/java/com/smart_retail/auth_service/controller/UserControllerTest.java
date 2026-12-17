package com.smart_retail.auth_service.controller;

import com.smart_retail.auth_service.dto.Dtos.RoleRequest;
import com.smart_retail.auth_service.dto.Dtos.StatusRequest;
import com.smart_retail.auth_service.dto.Dtos.UserResponse;
import com.smart_retail.auth_service.exception.ApiException;
import com.smart_retail.auth_service.model.Role;
import com.smart_retail.auth_service.model.User;
import com.smart_retail.auth_service.model.UserStatus;
import com.smart_retail.auth_service.service.AccountService;
import com.smart_retail.auth_service.service.AuthService;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private AuthService auth;

    @Mock
    private AccountService accounts;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private UserController controller;

    private User admin;
    private User customer;

    @BeforeEach
    void setUp() {

        admin = new User();
        admin.setId(2L);
        admin.setFullName("Test Admin");
        admin.setEmail("admin@example.com");
        admin.setRole(Role.SUPER_ADMIN);
        admin.setStatus(UserStatus.ACTIVE);

        customer = new User();
        customer.setId(1L);
        customer.setFullName("Test Customer");
        customer.setEmail("customer@example.com");
        customer.setPhone("0771234567");
        customer.setRole(Role.CUSTOMER);
        customer.setStatus(UserStatus.ACTIVE);
    }

    // 1. Super Admin successfully retrieves all users

    @Test
    void listUsersSuccessfully() {

        when(auth.requireAdmin(request))
                .thenReturn(admin);

        when(accounts.listUsers())
                .thenReturn(List.of(
                        UserResponse.from(customer),
                        UserResponse.from(admin)
                ));

        List<UserResponse> result =
                controller.list(request);

        assertNotNull(result);
        assertEquals(2, result.size());

        assertEquals(1L, result.get(0).id());
        assertEquals("Test Customer", result.get(0).fullName());
        assertEquals(Role.CUSTOMER, result.get(0).role());

        assertEquals(2L, result.get(1).id());
        assertEquals(Role.SUPER_ADMIN, result.get(1).role());

        verify(auth).requireAdmin(request);
        verify(accounts).listUsers();
    }

    // 2. Retrieve users when no records exist

    @Test
    void listUsersReturnsEmptyList() {

        when(auth.requireAdmin(request))
                .thenReturn(admin);

        when(accounts.listUsers())
                .thenReturn(List.of());

        List<UserResponse> result =
                controller.list(request);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(auth).requireAdmin(request);
        verify(accounts).listUsers();
    }

    // 3. Reject customer access to user management

    @Test
    void listUsersRejectsCustomer() {

        when(auth.requireAdmin(request))
                .thenThrow(new ApiException(
                        HttpStatus.FORBIDDEN,
                        "Super Admin access only"
                ));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> controller.list(request)
        );

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
        assertEquals(
                "Super Admin access only",
                exception.getMessage()
        );

        verify(auth).requireAdmin(request);
        verifyNoInteractions(accounts);
    }

    // 4. Reject unauthenticated access

    @Test
    void listUsersWithoutAuthentication() {

        when(auth.requireAdmin(request))
                .thenThrow(new ApiException(
                        HttpStatus.UNAUTHORIZED,
                        "Authentication required"
                ));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> controller.list(request)
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                exception.getStatus()
        );

        verify(auth).requireAdmin(request);
        verifyNoInteractions(accounts);
    }

    // 5. Successfully change a customer's role

    @Test
    void setRoleSuccessfully() {

        RoleRequest body =
                new RoleRequest(Role.SUPER_ADMIN);

        customer.setRole(Role.SUPER_ADMIN);

        UserResponse expected =
                UserResponse.from(customer);

        when(auth.requireAdmin(request))
                .thenReturn(admin);

        when(accounts.setRole(
                2L,
                1L,
                Role.SUPER_ADMIN
        )).thenReturn(expected);

        UserResponse result =
                controller.setRole(request, 1L, body);

        assertNotNull(result);
        assertSame(expected, result);
        assertEquals(1L, result.id());
        assertEquals(Role.SUPER_ADMIN, result.role());

        verify(auth).requireAdmin(request);

        verify(accounts).setRole(
                2L,
                1L,
                Role.SUPER_ADMIN
        );
    }

    // 6. Reject unauthorized role changes

    @Test
    void setRoleRejectsCustomer() {

        RoleRequest body =
                new RoleRequest(Role.SUPER_ADMIN);

        when(auth.requireAdmin(request))
                .thenThrow(new ApiException(
                        HttpStatus.FORBIDDEN,
                        "Super Admin access only"
                ));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> controller.setRole(
                        request,
                        1L,
                        body
                )
        );

        assertEquals(
                HttpStatus.FORBIDDEN,
                exception.getStatus()
        );

        verify(auth).requireAdmin(request);
        verifyNoInteractions(accounts);
    }

    // 7. Reject administrator changing their own role

    @Test
    void setRoleRejectsOwnAccount() {

        RoleRequest body =
                new RoleRequest(Role.CUSTOMER);

        when(auth.requireAdmin(request))
                .thenReturn(admin);

        when(accounts.setRole(
                2L,
                2L,
                Role.CUSTOMER
        )).thenThrow(new IllegalArgumentException(
                "You cannot change your own role"
        ));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> controller.setRole(
                        request,
                        2L,
                        body
                )
        );

        assertEquals(
                "You cannot change your own role",
                exception.getMessage()
        );

        verify(auth).requireAdmin(request);

        verify(accounts).setRole(
                2L,
                2L,
                Role.CUSTOMER
        );
    }

    // 8. Successfully disable a customer account

    @Test
    void setStatusSuccessfully() {

        StatusRequest body =
                new StatusRequest(UserStatus.DISABLED);

        customer.setStatus(UserStatus.DISABLED);

        UserResponse expected =
                UserResponse.from(customer);

        when(auth.requireAdmin(request))
                .thenReturn(admin);

        when(accounts.setStatus(
                2L,
                1L,
                UserStatus.DISABLED
        )).thenReturn(expected);

        UserResponse result =
                controller.setStatus(request, 1L, body);

        assertNotNull(result);
        assertSame(expected, result);
        assertEquals(1L, result.id());
        assertEquals(UserStatus.DISABLED, result.status());

        verify(auth).requireAdmin(request);

        verify(accounts).setStatus(
                2L,
                1L,
                UserStatus.DISABLED
        );
    }

    // 9. Reject unauthorized account status changes

    @Test
    void setStatusRejectsCustomer() {

        StatusRequest body =
                new StatusRequest(UserStatus.DISABLED);

        when(auth.requireAdmin(request))
                .thenThrow(new ApiException(
                        HttpStatus.FORBIDDEN,
                        "Super Admin access only"
                ));

        ApiException exception = assertThrows(
                ApiException.class,
                () -> controller.setStatus(
                        request,
                        1L,
                        body
                )
        );

        assertEquals(
                HttpStatus.FORBIDDEN,
                exception.getStatus()
        );

        verify(auth).requireAdmin(request);
        verifyNoInteractions(accounts);
    }

    // 10. Reject administrator disabling their own account

    @Test
    void setStatusRejectsOwnAccount() {

        StatusRequest body =
                new StatusRequest(UserStatus.DISABLED);

        when(auth.requireAdmin(request))
                .thenReturn(admin);

        when(accounts.setStatus(
                2L,
                2L,
                UserStatus.DISABLED
        )).thenThrow(new IllegalArgumentException(
                "You cannot disable your own account"
        ));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> controller.setStatus(
                        request,
                        2L,
                        body
                )
        );

        assertEquals(
                "You cannot disable your own account",
                exception.getMessage()
        );

        verify(auth).requireAdmin(request);

        verify(accounts).setStatus(
                2L,
                2L,
                UserStatus.DISABLED
        );
    }
}
