package com.dennis.pesa.features.sms.service;

import com.dennis.pesa.features.common.BusinessAccessService;
import com.dennis.pesa.features.sms.dto.*;
import com.dennis.pesa.features.transactions.service.AccountingEngine;
import com.dennis.pesa.models.*;
import com.dennis.pesa.models.enums.*;
import com.dennis.pesa.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class SmsIngestionService {

    private final RawSmsLogRepository rawSmsLogRepository;
    private final TransactionRepository transactionRepository;
    private final RuleRepository ruleRepository;
    private final CategoryRepository categoryRepository;
    private final MpesaParserEngine mpesaParserEngine;
    private final BusinessAccessService businessAccessService;
    private final AccountingEngine accountingEngine;

    @Transactional
    public SmsIngestEnvelope<SmsIngestData> processSingleSms(SmsIngestRequest request) {
        log.info("SMS ingestion started: sender={}, receivedAt={}", request.sender(), request.receivedAt());
        Business business = businessAccessService.requireCurrentBusiness();
        log.debug("Resolved current business for SMS ingestion: businessId={}", business.getId());

        String normalizedSender = normalizeSender(request.sender());
        String uniqueHash = sha256Hex(request.rawText());
        log.debug("Computed SMS fingerprint: sender={}, hashPrefix={}", normalizedSender, uniqueHash.substring(0, 12));

        Optional<RawSmsLog> existing = rawSmsLogRepository.findByUniqueHash(uniqueHash);
        if (existing.isPresent()) {
            RawSmsLog existingLog = existing.get();
            log.info("Duplicate SMS skipped: rawSmsLogId={}, status={}", existingLog.getId(), existingLog.getStatus());
            return new SmsIngestEnvelope<>(
                    "SUCCESS",
                    "SMS already ingested",
                    new SmsIngestData(existingLog.getId(), existingLog.getStatus().name(), true, null)
            );
        }

        RawSmsLog rawSmsLog = new RawSmsLog();
        rawSmsLog.setBusiness(business);
        rawSmsLog.setSender(normalizedSender);
        rawSmsLog.setRawText(request.rawText());
        rawSmsLog.setUniqueHash(uniqueHash);
        rawSmsLog.setStatus(RawSmsLogStatus.PENDING);
        rawSmsLog.setSmsTimestamp(request.receivedAt());
        RawSmsLog savedLog = rawSmsLogRepository.save(rawSmsLog);
        log.info("Raw SMS log created: rawSmsLogId={}, sender={}", savedLog.getId(), normalizedSender);

        Optional<ParsedMpesaData> parsedOptional = mpesaParserEngine.parse(request.rawText(), request.receivedAt());
        if (parsedOptional.isEmpty()) {
            savedLog.setStatus(RawSmsLogStatus.FAILED);
            savedLog.setErrorMessage("Regex match failed");
            rawSmsLogRepository.save(savedLog);
            log.warn("SMS parse failed: rawSmsLogId={}, reason=Regex match failed", savedLog.getId());

            return new SmsIngestEnvelope<>(
                    "SUCCESS",
                    "Failed to parse M-Pesa format",
                    new SmsIngestData(savedLog.getId(), savedLog.getStatus().name(), false, null)
            );
        }

        ParsedMpesaData parsed = parsedOptional.get();
        log.info("SMS parsed successfully: rawSmsLogId={}, mpesaCode={}, type={}, amount={}",
                savedLog.getId(), parsed.mpesaCode(), parsed.type(), parsed.amount());

        Category category = matchCategory(business.getId(), parsed.counterparty(), parsed.type());
        log.debug("Category resolution completed: businessId={}, counterparty={}, matchedCategoryId={}",
                business.getId(), parsed.counterparty(), category == null ? null : category.getId());

        TransactionEntity transaction = new TransactionEntity();
        transaction.setBusiness(business);
        transaction.setType(parsed.type());
        transaction.setAmount(parsed.amount());
        transaction.setFee(parsed.fee());
        transaction.setCounterparty(parsed.counterparty());
        transaction.setCategory(category);
        transaction.setPaymentMethod(resolvePaymentMethod(normalizedSender));
        transaction.setTransactionDate(parsed.transactionDate() == null ? Instant.now() : parsed.transactionDate());
        transaction.setStatus(category == null ? TransactionStatus.PENDING : TransactionStatus.CONFIRMED);
        transaction.setIsManual(Boolean.FALSE);
        transaction.setSmsRaw(request.rawText());
        transaction.setMpesaCode(parsed.mpesaCode());
        transaction.setRawSmsLog(savedLog);

        TransactionEntity savedTransaction = transactionRepository.save(transaction);
        log.info("Transaction persisted from SMS: transactionId={}, status={}, paymentMethod={}",
                savedTransaction.getId(), savedTransaction.getStatus(), savedTransaction.getPaymentMethod());

        if (savedTransaction.getStatus() == TransactionStatus.CONFIRMED) {
            log.debug("Creating accounting entries for confirmed transaction: transactionId={}", savedTransaction.getId());
            accountingEngine.createEntriesForConfirmedTransaction(savedTransaction);
        }

        savedLog.setStatus(RawSmsLogStatus.PARSED);
        rawSmsLogRepository.save(savedLog);
        log.info("SMS ingestion completed: rawSmsLogId={}, transactionId={}, status={}",
                savedLog.getId(), savedTransaction.getId(), savedLog.getStatus());

        return new SmsIngestEnvelope<>(
                "SUCCESS",
                "SMS ingested successfully",
                new SmsIngestData(savedLog.getId(), savedLog.getStatus().name(), false, parsed.mpesaCode())
        );
    }

    public SmsIngestEnvelope<List<SmsIngestData>> processBatchSms(BatchSmsIngestRequest batchRequest) {
        int totalMessages = batchRequest.messages() == null ? 0 : batchRequest.messages().size();
        log.info("Batch SMS ingestion started: totalMessages={}", totalMessages);

        List<SmsIngestData> responses = new ArrayList<>();
        int successCount = 0;
        int failureCount = 0;

        for (SmsIngestRequest sms : batchRequest.messages()) {
            try {
                SmsIngestEnvelope<SmsIngestData> single = processSingleSms(sms);
                responses.add(single.data());
                successCount++;
            } catch (Exception ex) {
                log.error("Batch SMS item failed: sender={}, receivedAt={}", sms.sender(), sms.receivedAt(), ex);
                responses.add(new SmsIngestData(null, RawSmsLogStatus.FAILED.name(), false, null));
                failureCount++;
            }
        }

        log.info("Batch SMS ingestion completed: total={}, successes={}, failures={}",
                totalMessages, successCount, failureCount);

        return new SmsIngestEnvelope<>("SUCCESS", "Batch ingestion completed", responses);
    }

    private Category matchCategory(Long businessId, String counterparty, TransactionType type) {
        String normalizedCounterparty = counterparty == null ? "" : counterparty.toLowerCase(Locale.ROOT);

        List<Rule> rules = ruleRepository.findByBusinessIdOrderByCreatedAtDesc(businessId);
        log.debug("Matching category by rules: businessId={}, counterparty={}, rulesCount={}",
                businessId, normalizedCounterparty, rules.size());

        for (Rule rule : rules) {
            String keyword = rule.getKeyword() == null ? "" : rule.getKeyword().toLowerCase(Locale.ROOT);
            if (rule.getMatchType() == RuleMatchType.EXACT && normalizedCounterparty.equals(keyword)) {
                log.debug("Category matched by EXACT rule: ruleId={}, categoryId={}",
                        rule.getId(), rule.getCategory() == null ? null : rule.getCategory().getId());
                return rule.getCategory();
            }
            if (rule.getMatchType() == RuleMatchType.CONTAINS && normalizedCounterparty.contains(keyword)) {
                log.debug("Category matched by CONTAINS rule: ruleId={}, categoryId={}",
                        rule.getId(), rule.getCategory() == null ? null : rule.getCategory().getId());
                return rule.getCategory();
            }
        }

        CategoryType categoryType = type == TransactionType.INCOME ? CategoryType.INCOME : CategoryType.EXPENSE;
        Category fallbackCategory = categoryRepository
                .findFirstByBusinessIdAndTypeAndIsDefaultTrue(businessId, categoryType)
                .orElse(null);
        log.debug("Category fallback applied: businessId={}, categoryType={}, fallbackCategoryId={}",
                businessId, categoryType, fallbackCategory == null ? null : fallbackCategory.getId());
        return fallbackCategory;
    }

    private String normalizeSender(String sender) {
        if (sender == null || sender.isBlank()) {
            return "MPESA";
        }
        return sender.trim().toUpperCase(Locale.ROOT);
    }

    private PaymentMethod resolvePaymentMethod(String sender) {
        if ("MPESA".equalsIgnoreCase(sender)) {
            return PaymentMethod.MPESA;
        }
        if ("KCB".equalsIgnoreCase(sender) || "EQUITY".equalsIgnoreCase(sender) || "BANK".equalsIgnoreCase(sender)) {
            return PaymentMethod.BANK;
        }
        return PaymentMethod.OTHER;
    }

    private String sha256Hex(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(text.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception ex) {
            log.error("Failed to compute SMS hash", ex);
            throw new IllegalStateException("Failed to compute SMS hash", ex);
        }
    }
}
