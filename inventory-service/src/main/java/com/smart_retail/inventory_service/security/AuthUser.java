package com.smart_retail.inventory_service.security;

public record AuthUser(Long id, String email, String role) {
}
