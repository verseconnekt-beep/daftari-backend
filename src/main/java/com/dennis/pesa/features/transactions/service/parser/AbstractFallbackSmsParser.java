package com.dennis.pesa.features.transactions.service.parser;

import com.dennis.pesa.features.transactions.dto.SmsTransactionRequestDto;
import com.dennis.pesa.models.enums.PaymentMethod;
import com.dennis.pesa.models.enums.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;

public abstract class AbstractFallbackSmsParser implements SmsParser {

    protected ParsedSmsTransaction fallback(SmsTransactionRequestDto dto, PaymentMethod paymentMethod) {
        BigDecimal amount = dto.getFallbackAmount();
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("SMS transaction amount is required");
        }

        TransactionType type = dto.getFallbackType() == null ? TransactionType.INCOME : dto.getFallbackType();
        Instant transactionDate = dto.getFallbackTransactionDate() == null ? Instant.now() : dto.getFallbackTransactionDate();
        BigDecimal fee = dto.getFallbackFee() == null ? BigDecimal.ZERO : dto.getFallbackFee();

        return ParsedSmsTransaction.builder()
                .paymentMethod(paymentMethod)
                .type(type)
                .amount(amount)
                .fee(fee)
                .counterparty(dto.getFallbackCounterparty())
                .mpesaCode(dto.getFallbackMpesaCode())
                .transactionDate(transactionDate)
                .rawMessage(dto.getRawMessage())
                .build();
    }
}
