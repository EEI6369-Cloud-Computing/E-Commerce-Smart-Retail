package com.smart_retail.order_service.dto;

public record OrderRequest(Long productId, Integer quantity) {
}