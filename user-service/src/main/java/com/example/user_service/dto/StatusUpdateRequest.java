package com.example.user_service.dto;

import jakarta.validation.constraints.NotBlank;

public record StatusUpdateRequest(
        @NotBlank(message = "Trạng thái không được để trống")
        String status
) {}
