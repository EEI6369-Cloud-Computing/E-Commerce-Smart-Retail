package com.smart_retail.auth_service.controller;

import com.smart_retail.auth_service.dto.Dtos.RoleRequest;
import com.smart_retail.auth_service.dto.Dtos.StatusRequest;
import com.smart_retail.auth_service.dto.Dtos.UserResponse;
import com.smart_retail.auth_service.model.User;
import com.smart_retail.auth_service.service.AccountService;
import com.smart_retail.auth_service.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Super Admin only
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final AuthService auth;
    private final AccountService accounts;

    public UserController(AuthService auth, AccountService accounts) {
        this.auth = auth;
        this.accounts = accounts;
    }

    @GetMapping
    public List<UserResponse> list(HttpServletRequest request) {
        auth.requireAdmin(request);
        return accounts.listUsers();
    }

    @PutMapping("/{id}/role")
    public UserResponse setRole(HttpServletRequest request, @PathVariable Long id,
                                @Valid @RequestBody RoleRequest body) {
        User admin = auth.requireAdmin(request);
        return accounts.setRole(admin.getId(), id, body.role());
    }

    @PutMapping("/{id}/status")
    public UserResponse setStatus(HttpServletRequest request, @PathVariable Long id,
                                  @Valid @RequestBody StatusRequest body) {
        User admin = auth.requireAdmin(request);
        return accounts.setStatus(admin.getId(), id, body.status());
    }
}
