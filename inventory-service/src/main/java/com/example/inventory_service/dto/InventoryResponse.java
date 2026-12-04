package com.example.inventory_service.dto;

public record InventoryResponse(
        Integer id,
        Integer productId,
        String location,
        Integer quantity,
        Integer minStockLevel,
        boolean lowStock,
        String updatedAt
) {}
