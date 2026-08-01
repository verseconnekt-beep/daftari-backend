package com.dennis.pesa.features.transactions.dto;

import com.dennis.pesa.models.enums.ReconciliationMatchStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ReconciliationMatchUpdateRequestDto {
    @NotNull(message = "Match status is required")
    private ReconciliationMatchStatus matchStatus;

    private Long transactionId;
    private String externalRef;
    private BigDecimal amount;
}
