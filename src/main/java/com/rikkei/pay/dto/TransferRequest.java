package com.rikkei.pay.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Yêu cầu chuyển khoản - DTO truyền từ AI Agent xuống Core Banking.
 *
 * @param senderAccountId       ID tài khoản nguồn của người dùng đang đăng nhập
 * @param receiverAccountNumber Số tài khoản người nhận
 * @param bankCode              Mã ngân hàng nhận (VD: VCB, TCB, MB, ...)
 * @param amount                Số tiền chuyển khoản (BigDecimal, tránh mất độ chính xác)
 * @param description           Nội dung chuyển khoản
 */
public record TransferRequest(

        @NotBlank(message = "senderAccountId không được để trống")
        String senderAccountId,

        @NotBlank(message = "Số tài khoản người nhận không được để trống")
        @Size(max = 20, message = "Số tài khoản người nhận không được vượt quá 20 ký tự")
        String receiverAccountNumber,

        @NotBlank(message = "Mã ngân hàng người nhận không được để trống")
        @Size(max = 10, message = "Mã ngân hàng không được vượt quá 10 ký tự")
        String bankCode,

        @NotNull(message = "Số tiền chuyển khoản không được để trống")
        @Positive(message = "Số tiền chuyển khoản phải lớn hơn 0")
        @DecimalMin(value = "10000", inclusive = false,
                message = "Số tiền chuyển khoản phải lớn hơn 10.000 VND")
        BigDecimal amount,

        @Size(max = 200, message = "Nội dung chuyển khoản không được vượt quá 200 ký tự")
        String description
) {

    public TransferRequest {
        if (description == null) {
            description = "";
        }
    }
}
