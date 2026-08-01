package com.dennis.pesa.features.transactions.dto;

import com.dennis.pesa.models.enums.PaymentMethod;
import com.dennis.pesa.models.enums.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
public class CreateTransactionRequestDto {
    @NotNull(message = "Type is required")
    private TransactionType type;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
    private BigDecimal amount;

    private BigDecimal fee;
    private String counterparty;
    private Long categoryId;

    @NotNull(message = "Payment method is required")
    private PaymentMethod paymentMethod;

    private Instant transactionDate;
    private String notes;
    private String mpesaCode;
}
