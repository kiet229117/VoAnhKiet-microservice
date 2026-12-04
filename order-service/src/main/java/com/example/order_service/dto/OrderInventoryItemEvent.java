package com.example.order_service.dto;

public record OrderInventoryItemEvent(
        Integer productId,
        String productName,
        Integer quantity
) {
}
