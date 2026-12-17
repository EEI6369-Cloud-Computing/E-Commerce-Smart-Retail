package com.smart_retail.inventory_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;

public final class Dtos {

    private Dtos() {}

    public record StockRequest(@NotNull @Min(0) Integer stockQuantity) {
    }

    public record ReserveRequest(
            @NotNull Long productId,
            @NotNull @Min(1) Integer quantity,
            @NotBlank String orderRef) {
    }

    public record ReservationResponse(
            Long reservationId, Long productId, String productName, String sku, BigDecimal unitPrice) {
    }

    public record CategoryRequest(
        @NotBlank String name,
        String description) {
}

public record ProductRequest(
        @NotBlank String name,
        @NotBlank String sku,
        String description,
        @NotNull @DecimalMin(value = "0.0", inclusive = false) BigDecimal price,
        @NotNull @Min(0) Integer stockQuantity,
        @Min(0) Integer lowStockThreshold,
        Long categoryId) {
}
}
