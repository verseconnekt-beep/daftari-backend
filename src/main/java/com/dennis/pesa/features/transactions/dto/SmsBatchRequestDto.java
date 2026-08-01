package com.dennis.pesa.features.transactions.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class SmsBatchRequestDto {
    @Valid
    @NotEmpty(message = "Transactions are required")
    private List<SmsTransactionRequestDto> transactions;
}
