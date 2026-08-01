package com.dennis.pesa.features.transactions.dto;

import com.dennis.pesa.models.enums.RuleMatchType;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class RuleResponseDto {
    private Long id;
    private String keyword;
    private Long categoryId;
    private String categoryName;
    private Boolean autoConfirm;
    private RuleMatchType matchType;
    private Instant createdAt;
}
