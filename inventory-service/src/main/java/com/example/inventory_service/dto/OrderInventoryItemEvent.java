package com.example.inventory_service.dto;

public record OrderInventoryItemEvent(
        Integer productId,
        String productName,
        Integer quantity
) {
}
