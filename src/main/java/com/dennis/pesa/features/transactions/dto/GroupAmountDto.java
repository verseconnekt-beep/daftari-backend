package com.dennis.pesa.features.transactions.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class GroupAmountDto {
    private String key;
    private BigDecimal amount;
}
