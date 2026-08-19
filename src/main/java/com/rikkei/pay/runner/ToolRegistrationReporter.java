package com.rikkei.pay.runner;

import com.rikkei.pay.dto.TransferRequest;
import com.rikkei.pay.dto.TransferResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.function.Function;

/**
 * Ghi log khởi động chứng minh Spring Context đã đăng ký Bean Function
 * {@code bankTransferTool} dưới dạng một AI Tool (ToolCallback) của Spring AI.
 */
@Component
public class ToolRegistrationReporter implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(ToolRegistrationReporter.class);

    private final ApplicationContext context;
    private final Function<TransferRequest, TransferResponse> bankTransferTool;

    public ToolRegistrationReporter(ApplicationContext context,
                                    Function<TransferRequest, TransferResponse> bankTransferTool) {
        this.context = context;
        this.bankTransferTool = bankTransferTool;
    }

    @Override
    public void run(ApplicationArguments args) {
        log.info("==========================================================================");
        log.info("SPRING CONTEXT - ĐĂNG KÝ BEAN FUNCTION BANK TRANSFER TOOL");
        log.info("==========================================================================");

        String[] functionBeanNames = context.getBeanNamesForType(Function.class);
        for (String name : functionBeanNames) {
            log.info(">> Function Bean đã đăng ký trong Spring Context: '{}' (type Function<TransferRequest, TransferResponse>, class {})",
                    name, context.getBean(name).getClass().getName());
        }

        ToolCallback tool = context.getBean(ToolCallback.class);
        ToolDefinition definition = tool.getToolDefinition();
        log.info(">> AI Tool được đăng ký (ToolCallback):");
        log.info("   - Tool name        : {}", definition.name());
        log.info("   - Description      : {}", definition.description().replace('\n', ' '));
        log.info("   - Input JSON Schema: {}", definition.inputSchema());

        log.info("==========================================================================");
        log.info("DEMO GỌI TOOL (MÔ PHỎNG LLM GỌI FUNCTION)");
        log.info("==========================================================================");

        TransferResponse success = bankTransferTool.apply(new TransferRequest(
                "ACC-000123", "0099887766", "VCB", new BigDecimal("120000.00"), "Thanh toan hoa don dien"));
        log.info(">> [Gọi tool - đủ tiền    ] {}", success);

        TransferResponse failed = bankTransferTool.apply(new TransferRequest(
                "ACC-000123", "0099887766", "VCB", new BigDecimal("999999999.00"), "Chuyen khoan qua lon"));
        log.info(">> [Gọi tool - thiếu tiền  ] {}", failed);
    }
}
