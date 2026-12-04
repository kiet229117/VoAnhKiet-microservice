package com.example.notification_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NotificationRequest(
        @NotBlank(message = "Tiêu đề thông báo không được để trống")
        @Size(max = 200, message = "Tiêu đề tối đa 200 ký tự")
        String title,

        @Size(max = 1000, message = "Nội dung tối đa 1000 ký tự")
        String content,

        @Size(max = 50, message = "Loại thông báo tối đa 50 ký tự")
        String type,

        @Size(max = 100, message = "Mã tham chiếu tối đa 100 ký tự")
        String referenceId,

        @Size(max = 100, message = "Người nhận tối đa 100 ký tự")
        String recipient,

        Boolean isRead
) {}
