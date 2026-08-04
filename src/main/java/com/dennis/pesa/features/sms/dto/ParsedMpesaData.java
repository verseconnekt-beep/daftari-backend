package com.dennis.pesa.features.sms.dto;

import com.dennis.pesa.models.enums.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;

public record ParsedMpesaData(
        String mpesaCode,
        TransactionType type,
        BigDecimal amount,
        BigDecimal fee,
        String counterparty,
        Instant transactionDate
) {
}
