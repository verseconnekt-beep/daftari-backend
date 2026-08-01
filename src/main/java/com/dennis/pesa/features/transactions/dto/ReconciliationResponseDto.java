package com.dennis.pesa.features.transactions.dto;

import com.dennis.pesa.models.enums.ReconciliationAccountType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Data
@Builder
public class ReconciliationResponseDto {
    private Long id;
    private ReconciliationAccountType accountType;
    private LocalDate statementDate;
    private BigDecimal statementBalance;
    private Boolean isCompleted;
    private Instant createdAt;
}
