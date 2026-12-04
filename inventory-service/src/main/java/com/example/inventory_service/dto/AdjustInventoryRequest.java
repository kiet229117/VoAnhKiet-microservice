package com.example.inventory_service.dto;

import jakarta.validation.constraints.*;

public record AdjustInventoryRequest(
        @NotNull(message = "Mã sản phẩm không được để trống")
        @Positive(message = "Mã sản phẩm phải lớn hơn 0")
        Integer productId,

        @NotNull(message = "Số lượng thực tế không được để trống")
        @PositiveOrZero(message = "Số lượng thực tế phải lớn hơn hoặc bằng 0")
        Integer actualQuantity,

        @Size(max = 200, message = "Lý do kiểm kê tối đa 200 ký tự")
        String reason
) {}
