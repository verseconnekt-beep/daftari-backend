package com.dennis.pesa.features.transactions.dto;

import com.dennis.pesa.models.enums.ReconciliationAccountType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ReconciliationStartRequestDto {
    @NotNull(message = "Account type is required")
    private ReconciliationAccountType accountType;

    @NotNull(message = "Statement date is required")
    private LocalDate statementDate;

    @NotNull(message = "Statement balance is required")
    private BigDecimal statementBalance;
}
