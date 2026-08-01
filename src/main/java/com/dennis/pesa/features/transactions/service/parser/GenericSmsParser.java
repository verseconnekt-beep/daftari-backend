package com.dennis.pesa.features.transactions.service.parser;

import com.dennis.pesa.features.transactions.dto.SmsTransactionRequestDto;
import com.dennis.pesa.models.enums.PaymentMethod;
import org.springframework.stereotype.Component;

@Component
public class GenericSmsParser extends AbstractFallbackSmsParser {
    @Override
    public boolean supports(PaymentMethod paymentMethod) {
        return PaymentMethod.CASH == paymentMethod || PaymentMethod.OTHER == paymentMethod;
    }

    @Override
    public ParsedSmsTransaction parse(SmsTransactionRequestDto dto) {
        return fallback(dto, dto.getPaymentMethod());
    }
}
