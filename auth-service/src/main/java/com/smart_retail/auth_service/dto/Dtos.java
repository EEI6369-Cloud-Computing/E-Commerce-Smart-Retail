package com.smart_retail.auth_service.dto;

import com.smart_retail.auth_service.model.Role;
import com.smart_retail.auth_service.model.User;
import com.smart_retail.auth_service.model.UserStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class Dtos {

    private Dtos() {}

    // No "role" field here on purpose: public sign-up can only ever create a CUSTOMER.
    public record RegisterRequest(
            @NotBlank String fullName,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 8, message = "must be at least 8 characters") String password) {
    }

    public record LoginRequest(@NotBlank String email, @NotBlank String password) {
    }

    public record UserResponse(Long id, String fullName, String email, String phone, Role role, UserStatus status) {
        public static UserResponse from(User u) {
            return new UserResponse(u.getId(), u.getFullName(), u.getEmail(), u.getPhone(), u.getRole(), u.getStatus());
        }
    }

    public record AuthResponse(String token, UserResponse user) {
    }

    public record UpdateProfileRequest(@NotBlank String fullName, String phone) {
    }

    public record AddressRequest(
            String label,
            @NotBlank String line1,
            String line2,
            @NotBlank String city,
            String postalCode,
            @NotBlank String country,
            boolean defaultAddress) {
    }

    public record RoleRequest(@NotNull Role role) {
    }

    public record StatusRequest(@NotNull UserStatus status) {
    }
}
