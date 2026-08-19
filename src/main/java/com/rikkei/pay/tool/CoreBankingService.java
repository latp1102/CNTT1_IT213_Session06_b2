package com.rikkei.pay.tool;

import com.rikkei.pay.dto.TransferRequest;
import com.rikkei.pay.dto.TransferResponse;
import com.rikkei.pay.dto.TransferStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Giả lập quá trình xử lý chuyển khoản của Core Banking.
 *
 * <p>Bean này thực thi {@code java.util.function.Function<TransferRequest, TransferResponse>}
 * và được Spring AI bọc lại thành một AI Tool (Function Calling) có tên {@code bankTransferTool}.</p>
 *
 * <p>Luồng xử lý:
 * <ol>
 *     <li>Kiểm tra số dư tài khoản nguồn (mặc định số dư giả lập cố định).</li>
 *     <li>Nếu số dư đủ: trừ tiền, sinh {@code transactionId} ngẫu nhiên, trả về {@code SUCCESS}.</li>
 *     <li>Nếu thiếu tiền: trả về {@code FAILED} kèm thông báo tương ứng.</li>
 * </ol>
 * </p>
 */
public class CoreBankingService implements Function<TransferRequest, TransferResponse> {

    private static final Logger log = LoggerFactory.getLogger(CoreBankingService.class);

    /**
     * Số dư giả lập cho từng tài khoản nguồn.
     */
    private final Map<String, BigDecimal> accountBalances = new ConcurrentHashMap<>(Map.of(
            "ACC-000123", new BigDecimal("500000.00"),
            "ACC-000456", new BigDecimal("80000.00")
    ));

    @Override
    public TransferResponse apply(TransferRequest request) {
        log.info("[Core Banking] Nhận yêu cầu chuyển khoản: sender={} -> receiver={} @ bank={}, amount={} VND, desc='{}'",
                request.senderAccountId(), request.receiverAccountNumber(), request.bankCode(),
                request.amount(), request.description());

        BigDecimal balance = accountBalances.getOrDefault(request.senderAccountId(), BigDecimal.ZERO);

        if (balance.compareTo(request.amount()) < 0) {
            String message = String.format(
                    "Chuyển khoản thất bại: số dư tài khoản %s không đủ (số dư %s VND, cần %s VND)",
                    request.senderAccountId(), balance.toPlainString(), request.amount().toPlainString());
            log.warn("[Core Banking] {}", message);
            return new TransferResponse(generateTransactionId(), TransferStatus.FAILED, message);
        }

        accountBalances.put(request.senderAccountId(), balance.subtract(request.amount()));

        String transactionId = generateTransactionId();
        String message = String.format(
                "Chuyển khoản thành công %s VND từ %s đến %s @ %s",
                request.amount().toPlainString(), request.senderAccountId(),
                request.receiverAccountNumber(), request.bankCode());
        log.info("[Core Banking] {} | transactionId={}", message, transactionId);

        return new TransferResponse(transactionId, TransferStatus.SUCCESS, message);
    }

    /**
     * Sinh mã giao dịch ngẫu nhiên dạng {@code TX<12 ký tự hex>}.
     */
    private String generateTransactionId() {
        String randomPart = UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        return "TX" + randomPart;
    }
}
