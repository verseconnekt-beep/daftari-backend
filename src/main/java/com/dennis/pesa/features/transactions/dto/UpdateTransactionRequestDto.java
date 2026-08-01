package com.dennis.pesa.features.transactions.dto;

import com.dennis.pesa.models.enums.PaymentMethod;
import com.dennis.pesa.models.enums.TransactionType;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
public class UpdateTransactionRequestDto {
    private TransactionType type;
    private BigDecimal amount;
    private BigDecimal fee;
    private String counterparty;
    private Long categoryId;
    private PaymentMethod paymentMethod;
    private Instant transactionDate;
    private String notes;
    private String mpesaCode;
}
