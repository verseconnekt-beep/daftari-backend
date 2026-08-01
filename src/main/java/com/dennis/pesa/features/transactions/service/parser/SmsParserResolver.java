package com.dennis.pesa.features.transactions.service.parser;

import com.dennis.pesa.models.enums.PaymentMethod;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SmsParserResolver {

    private final List<SmsParser> parsers;

    public SmsParser resolve(PaymentMethod paymentMethod) {
        return parsers.stream()
                .filter(parser -> parser.supports(paymentMethod))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No SMS parser available for " + paymentMethod));
    }
}
