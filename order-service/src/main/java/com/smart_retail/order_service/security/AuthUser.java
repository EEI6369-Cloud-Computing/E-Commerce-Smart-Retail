package com.smart_retail.order_service.security;

public record AuthUser(Long id, String email, String role) {
}
