package com.example.notification_service.dto;

public record NotificationResponse(
        Integer id,
        String title,
        String content,
        String type,
        String referenceId,
        String recipient,
        Boolean isRead,
        String createdAt
) {}
