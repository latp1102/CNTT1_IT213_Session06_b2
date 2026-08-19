package com.rikkei.pay.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Kết quả giao dịch do Core Banking trả về.
 *
 * @param transactionId Mã giao dịch duy nhất
 * @param status        Trạng thái giao dịch: SUCCESS hoặc FAILED
 * @param message       Thông báo chi tiết
 */
public record TransferResponse(

        @NotBlank(message = "Mã giao dịch (transactionId) không được để trống")
        String transactionId,

        @NotNull(message = "Trạng thái giao dịch (status) không được để trống")
        TransferStatus status,

        @NotBlank(message = "Thông báo chi tiết (message) không được để trống")
        String message
) {
}
