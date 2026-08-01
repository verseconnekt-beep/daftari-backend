package com.dennis.pesa.features.transactions.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class BulkConfirmRequestDto {
    @NotEmpty(message = "Transaction ids are required")
    private List<Long> transactionIds;
}
