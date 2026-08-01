package com.dennis.pesa.features.transactions.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class MonthlyTrendDto {
    private String month;
    private BigDecimal income;
    private BigDecimal expense;
}
