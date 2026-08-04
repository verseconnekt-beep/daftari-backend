package com.dennis.pesa.features.sms.dto;

public record SmsIngestEnvelope<T>(
        String status,
        String message,
        T data
) {
}
