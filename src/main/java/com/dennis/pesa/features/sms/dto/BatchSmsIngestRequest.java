package com.dennis.pesa.features.sms.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record BatchSmsIngestRequest(
        @NotEmpty(message = "Messages list cannot be empty")
        @Valid
        List<SmsIngestRequest> messages
) {
}
