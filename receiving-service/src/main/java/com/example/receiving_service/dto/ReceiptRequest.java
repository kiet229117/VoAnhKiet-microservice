package com.example.receiving_service.dto;

import jakarta.validation.constraints.*;

public record ReceiptRequest(
        @Size(max = 50, message = "Mã phiếu nhập tối đa 50 ký tự")
        String grnCode,

        @Positive(message = "Mã đơn hàng phải lớn hơn 0")
        Integer orderId,

        @NotNull(message = "Mã sản phẩm không được để trống")
        @Positive(message = "Mã sản phẩm phải lớn hơn 0")
        Integer productId,

        @NotNull(message = "Số lượng đặt không được để trống")
        @Min(value = 1, message = "Số lượng đặt phải lớn hơn 0")
        Integer orderedQty,

        @PositiveOrZero(message = "Số lượng thực nhận phải >= 0")
        Integer receivedQty,

        @PositiveOrZero(message = "Số lượng lỗi/trả lại phải >= 0")
        Integer rejectedQty,

        @NotBlank(message = "Vị trí kệ không được để trống")
        @Size(max = 100, message = "Vị trí kệ tối đa 100 ký tự")
        String location,

        @Positive(message = "Mã thủ kho phải lớn hơn 0")
        Integer receivedByUserId,

        @Size(max = 150, message = "Tên thủ kho tối đa 150 ký tự")
        String receivedBy
) {}
