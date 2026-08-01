package com.dennis.pesa.features.transactions.service.parser;

import com.dennis.pesa.features.transactions.dto.SmsTransactionRequestDto;
import com.dennis.pesa.models.enums.PaymentMethod;

public interface SmsParser {
    boolean supports(PaymentMethod paymentMethod);
    ParsedSmsTransaction parse(SmsTransactionRequestDto dto);
}
