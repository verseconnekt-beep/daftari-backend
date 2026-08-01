package com.dennis.pesa.features.transactions.dto;

import com.dennis.pesa.models.enums.RuleMatchType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CategorizeTransactionRequestDto {
    @NotNull(message = "Category id is required")
    private Long categoryId;

    private Boolean alwaysUseRule = Boolean.FALSE;
    private Boolean autoConfirmRule = Boolean.FALSE;
    private String keyword;
    private RuleMatchType matchType = RuleMatchType.CONTAINS;
}
