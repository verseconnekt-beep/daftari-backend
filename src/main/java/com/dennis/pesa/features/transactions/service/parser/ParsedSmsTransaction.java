package com.dennis.pesa.features.transactions.service.parser;

import com.dennis.pesa.models.enums.PaymentMethod;
import com.dennis.pesa.models.enums.TransactionType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
public class ParsedSmsTransaction {
    private PaymentMethod paymentMethod;
    private TransactionType type;
    private BigDecimal amount;
    private BigDecimal fee;
    private String counterparty;
    private String mpesaCode;
    private Instant transactionDate;
    private String rawMessage;
}
