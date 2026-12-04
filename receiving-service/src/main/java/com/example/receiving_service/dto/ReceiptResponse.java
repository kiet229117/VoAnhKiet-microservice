package com.example.receiving_service.dto;

public record ReceiptResponse(
        Integer id,
        String grnCode,
        Integer orderId,
        Integer productId,
        Integer orderedQty,
        Integer receivedQty,
        Integer rejectedQty,
        String location,
        Integer receivedByUserId,
        String receivedBy,
        String status,
        String note,
        String receivedDate,
        String completedAt,
        String cancelledAt
) {}
