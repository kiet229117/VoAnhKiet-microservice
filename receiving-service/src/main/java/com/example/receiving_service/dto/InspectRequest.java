package com.example.receiving_service.dto;

import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record InspectRequest(
        @PositiveOrZero(message = "Số lượng thực nhận phải >= 0")
        Integer receivedQty,

        @PositiveOrZero(message = "Số lượng lỗi phải >= 0")
        Integer rejectedQty,

        @Size(max = 100, message = "Vị trí kệ tối đa 100 ký tự")
        String location,

        @Size(max = 500, message = "Ghi chú tối đa 500 ký tự")
        String note
) {}
