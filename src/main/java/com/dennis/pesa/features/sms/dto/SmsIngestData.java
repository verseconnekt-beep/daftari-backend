package com.dennis.pesa.features.sms.dto;

public record SmsIngestData(
        Long logId,
        String status,
        boolean isDuplicate,
        String mpesaCode
) {
}
