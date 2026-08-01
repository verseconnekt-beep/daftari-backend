package com.dennis.pesa.features.transactions.dto;

import com.dennis.pesa.models.enums.ReconciliationMatchStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class ReconciliationMatchResponseDto {
    private Long id;
    private Long reconciliationId;
    private Long transactionId;
    private ReconciliationMatchStatus matchStatus;
    private String externalRef;
    private BigDecimal amount;
}
