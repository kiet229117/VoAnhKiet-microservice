package com.example.user_service.dto;

public record UserResponse(
        Integer id,
        String username,
        String fullName,
        String role,
        String email,
        String warehouse,
        String status
) {}
