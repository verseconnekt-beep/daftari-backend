package com.dennis.pesa.features.transactions.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class SplitTransactionRequestDto {
    @Valid
    @NotEmpty(message = "At least one split item is required")
    private List<SplitItemDto> splits;
}
