package com.dennis.pesa.features.transactions.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class SummaryTotalsDto {
    private BigDecimal totalIn;
    private BigDecimal totalOut;
    private BigDecimal net;
}
