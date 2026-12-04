package com.example.order_service.dto;

import java.util.List;

public record OrderInventoryEvent(
        Integer orderId,
        String orderCode,
        String supplierName,
        String action,
        List<OrderInventoryItemEvent> items
) {
}
