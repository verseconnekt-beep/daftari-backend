package com.dennis.pesa.features.transactions.dto;

import com.dennis.pesa.models.enums.PaymentMethod;
import com.dennis.pesa.models.enums.TransactionType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
public class SmsTransactionRequestDto {
    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;

    private String rawMessage;
    private TransactionType fallbackType;
    private BigDecimal fallbackAmount;
    private BigDecimal fallbackFee;
    private String fallbackCounterparty;
    private Instant fallbackTransactionDate;
    private String fallbackMpesaCode;
}
