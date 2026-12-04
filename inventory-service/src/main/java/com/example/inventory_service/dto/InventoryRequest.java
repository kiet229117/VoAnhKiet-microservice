package com.example.inventory_service.dto;

import jakarta.validation.constraints.*;

public record InventoryRequest(
        @NotNull(message = "Mã sản phẩm không được để trống")
        @Positive(message = "Mã sản phẩm phải lớn hơn 0")
        Integer productId,

        @NotBlank(message = "Vị trí kệ không được để trống")
        @Size(max = 100, message = "Vị trí kệ tối đa 100 ký tự")
        String location,

        @NotNull(message = "Số lượng tồn không được để trống")
        @PositiveOrZero(message = "Số lượng tồn phải lớn hơn hoặc bằng 0")
        Integer quantity,

        @PositiveOrZero(message = "Định mức tối thiểu phải lớn hơn hoặc bằng 0")
        Integer minStockLevel
) {}
