package com.dennis.pesa.features.transactions.dto;

import com.dennis.pesa.models.enums.RuleMatchType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RuleRequestDto {
    @NotBlank(message = "Keyword is required")
    private String keyword;

    @NotNull(message = "Category id is required")
    private Long categoryId;

    private Boolean autoConfirm = Boolean.FALSE;
    private RuleMatchType matchType = RuleMatchType.CONTAINS;
}
