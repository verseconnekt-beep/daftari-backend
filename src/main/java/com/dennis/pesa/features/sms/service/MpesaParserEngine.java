package com.dennis.pesa.features.sms.service;

import com.dennis.pesa.features.sms.dto.ParsedMpesaData;
import com.dennis.pesa.models.enums.TransactionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class MpesaParserEngine {

    private static final Pattern RECEIVED_PATTERN = Pattern.compile(
            "^(?<code>\\w+)\\s+Confirmed\\.\\s+You have received\\s+Ksh\\s*(?<amount>[\\d,]+\\.\\d{2})\\s+from\\s+(?<sender>.+?)\\s+on\\s+(?<date>\\d{1,2}/\\d{1,2}/\\d{2})\\s+at\\s+(?<time>\\d{1,2}:\\d{2}\\s*[AP]M)",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern PAID_PATTERN = Pattern.compile(
            "^(?<code>\\w+)\\s+Confirmed\\.\\s+Ksh\\s*(?<amount>[\\d,]+\\.\\d{2})\\s+(?:paid to|sent to)\\s+(?<recipient>.+?)\\.\\s+on\\s+(?<date>\\d{1,2}/\\d{1,2}/\\d{2})\\s+at\\s+(?<time>\\d{1,2}:\\d{2}\\s*[AP]M)",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern FEE_PATTERN = Pattern.compile(
            "Transaction cost,\\s*Ksh\\s*(?<fee>[\\d,]+\\.\\d{2})",
            Pattern.CASE_INSENSITIVE
    );

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("d/M/yy h:mm a", Locale.ENGLISH);

    public Optional<ParsedMpesaData> parse(String rawText, Instant fallbackReceivedAt) {
        if (rawText == null || rawText.isBlank()) {
            return Optional.empty();
        }

        Matcher incomeMatcher = RECEIVED_PATTERN.matcher(rawText);
        if (incomeMatcher.find()) {
            return Optional.of(buildParsedData(incomeMatcher, TransactionType.INCOME, "sender", rawText, fallbackReceivedAt));
        }

        Matcher expenseMatcher = PAID_PATTERN.matcher(rawText);
        if (expenseMatcher.find()) {
            return Optional.of(buildParsedData(expenseMatcher, TransactionType.EXPENSE, "recipient", rawText, fallbackReceivedAt));
        }

        return Optional.empty();
    }

    private ParsedMpesaData buildParsedData(
            Matcher matcher,
            TransactionType type,
            String counterpartyGroup,
            String rawText,
            Instant fallbackReceivedAt
    ) {
        String code = matcher.group("code");
        BigDecimal amount = new BigDecimal(matcher.group("amount").replace(",", ""));
        String counterparty = matcher.group(counterpartyGroup).trim();

        Instant transactionDate = parseInstant(matcher.group("date"), matcher.group("time"), fallbackReceivedAt);

        BigDecimal fee = BigDecimal.ZERO;
        Matcher feeMatcher = FEE_PATTERN.matcher(rawText);
        if (feeMatcher.find()) {
            fee = new BigDecimal(feeMatcher.group("fee").replace(",", ""));
        }

        return new ParsedMpesaData(code, type, amount, fee, counterparty, transactionDate);
    }

    private Instant parseInstant(String date, String time, Instant fallbackReceivedAt) {
        try {
            LocalDateTime localDateTime = LocalDateTime.parse(date + " " + time.toUpperCase(Locale.ENGLISH), DATE_TIME_FORMATTER);
            return localDateTime.toInstant(ZoneOffset.UTC);
        } catch (Exception ex) {
            return fallbackReceivedAt == null ? Instant.now() : fallbackReceivedAt;
        }
    }
}
