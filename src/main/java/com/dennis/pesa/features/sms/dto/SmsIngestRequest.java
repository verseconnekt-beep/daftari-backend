package com.dennis.pesa.features.sms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record SmsIngestRequest(
        String sender,
        @NotBlank(message = "Raw text cannot be empty")
        String rawText,
        @NotNull(message = "Received timestamp is required")
        Instant receivedAt
) {
}
