package com.rikkei.pay.config;

import com.rikkei.pay.dto.TransferRequest;
import com.rikkei.pay.dto.TransferResponse;
import com.rikkei.pay.tool.CoreBankingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Function;

/**
 * Cấu hình đăng ký Bean {@code bankTransferTool} - một {@code Function<TransferRequest, TransferResponse>}
 * được Spring AI giới thiệu cho LLM như một AI Tool (Function Calling) khi cần thực hiện chuyển khoản.
 */
@Configuration
public class BankingToolConfiguration {

    private static final Logger log = LoggerFactory.getLogger(BankingToolConfiguration.class);

    /**
     * Tên tool khai báo cho LLM.
     */
    public static final String BANK_TRANSFER_TOOL_NAME = "bankTransferTool";

    /**
     * Metadata (description) mô tả chi tiết công dụng và tham số đầu vào của tool.
     * Được truyền vào LLM để mô hình biết khi nào nên gọi tool này.
     */
    public static final String BANK_TRANSFER_TOOL_DESCRIPTION = """
            Chuyển tiền từ tài khoản nguồn của người dùng đang đăng nhập tới số tài khoản người nhận
            tại một ngân hàng nội địa. Tool này thực hiện toàn bộ nghiệp vụ chuyển khoản thay mặt khách hàng
            và chỉ nên được gọi khi khách hàng có ý định chuyển tiền / thanh toán cho một tài khoản đích.

            Tham số đầu vào (TransferRequest):
              - senderAccountId       (String, bắt buộc): ID tài khoản nguồn của người dùng đang đăng nhập.
              - receiverAccountNumber (String, bắt buộc): Số tài khoản người nhận, không được để trống.
              - bankCode              (String, bắt buộc): Mã ngân hàng người nhận. Chỉ chấp nhận các mã hợp lệ:
                                                 VCB, TCB, MB, ACB, VIB, BIDV, VPB, TPB.
              - amount                (BigDecimal, bắt buộc): Số tiền chuyển khoản (đơn vị VND).
                                                 Bắt buộc lớn hơn 10.000 VND. Dùng BigDecimal để giữ độ chính xác.
              - description           (String, tùy chọn): Nội dung chuyển khoản, tối đa 200 ký tự.

            Kết quả trả về (TransferResponse):
              - transactionId: Mã giao dịch duy nhất do Core Banking sinh ra.
              - status:        SUCCESS nếu giao dịch thành công, FAILED nếu thất bại (vd: số dư không đủ).
              - message:       Thông báo chi tiết về kết quả giao dịch.

            Lưu ý: Chỉ thực hiện tool này sau khi đã thu thập đầy đủ và xác nhận thông tin với khách hàng.
            """;

    /**
     * Bean Function đóng vai trò là Tool của Core Banking.
     * Tên bean mặc định theo tên method: {@code bankTransferTool}.
     */
    @Bean
    public Function<TransferRequest, TransferResponse> bankTransferTool() {
        log.info("[Bean] Đang đăng ký Function Bean 'bankTransferTool' (Function<TransferRequest, TransferResponse>)...");
        return new CoreBankingService();
    }

    /**
     * Bọc Function {@code bankTransferTool} thành một {@link ToolCallback} của Spring AI
     * kèm metadata (description) chi tiết để LLM nhận diện và gọi đúng tool.
     */
    @Bean
    public ToolCallback bankTransferToolCallback(
            Function<TransferRequest, TransferResponse> bankTransferTool) {
        log.info("[Tool] Đang bọc Function 'bankTransferTool' thành Spring AI ToolCallback...");
        return FunctionToolCallback.builder(BANK_TRANSFER_TOOL_NAME, bankTransferTool)
                .description(BANK_TRANSFER_TOOL_DESCRIPTION)
                .inputType(TransferRequest.class)
                .build();
    }
}
