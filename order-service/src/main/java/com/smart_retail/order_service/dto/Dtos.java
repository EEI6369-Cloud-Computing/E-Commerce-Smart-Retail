package com.smart_retail.order_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public final class Dtos {

    private Dtos() {}

    // ---- what we read from inventory-service ----
    public record ProductResponse(Long id, String name, String sku, BigDecimal price, Integer stockQuantity) {
    }

    public record ReservationResponse(
            Long reservationId, Long productId, String productName, String sku, BigDecimal unitPrice) {
    }

    // ---- what we send to inventory-service ----
    public record ReserveBody(Long productId, Integer quantity, String orderRef) {
    }

    // ---- what the frontend sends to us ----
    public record AddCartItemRequest(@NotNull Long productId, @NotNull @Min(1) Integer quantity) {
    }

    public record UpdateCartItemRequest(@NotNull @Min(1) Integer quantity) {
    }

    public record CheckoutRequest(@NotBlank String shippingAddress) {
    }

    public record StatusRequest(@NotBlank String status) {
    }
}
