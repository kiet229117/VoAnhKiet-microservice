package com.example.inventory_service.dto;

import jakarta.validation.constraints.*;

public record InboundStockRequest(
        @NotNull(message = "Mã sản phẩm không được để trống")
        @Positive(message = "Mã sản phẩm phải lớn hơn 0")
        Integer productId,

        @NotNull(message = "Số lượng nhập không được để trống")
        @Min(value = 1, message = "Số lượng nhập phải lớn hơn 0")
        Integer quantity,

        @Size(max = 100, message = "Vị trí kệ tối đa 100 ký tự")
        String location,

        @Size(max = 100, message = "Mã tham chiếu tối đa 100 ký tự")
        String referenceId
) {}
