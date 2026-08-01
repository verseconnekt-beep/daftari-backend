package com.dennis.pesa.features.transactions.dto;

import com.dennis.pesa.models.enums.PaymentMethod;
import com.dennis.pesa.models.enums.TransactionStatus;
import com.dennis.pesa.models.enums.TransactionType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
public class TransactionResponseDto {
    private Long id;
    private TransactionType type;
    private BigDecimal amount;
    private BigDecimal fee;
    private String counterparty;
    private Long categoryId;
    private String categoryName;
    private PaymentMethod paymentMethod;
    private Instant transactionDate;
    private TransactionStatus status;
    private Boolean isManual;
    private String mpesaCode;
    private String notes;
    private Long parentSplitId;
    private Long journalEntryId;
    private Instant createdAt;
    private Instant updatedAt;
}
