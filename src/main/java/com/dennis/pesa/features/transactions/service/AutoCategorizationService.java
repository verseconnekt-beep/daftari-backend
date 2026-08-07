package com.dennis.pesa.features.transactions.service;

import com.dennis.pesa.models.Rule;
import com.dennis.pesa.models.TransactionEntity;
import com.dennis.pesa.models.enums.RuleMatchType;
import com.dennis.pesa.models.enums.TransactionStatus;
import com.dennis.pesa.repository.RuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
@Slf4j
@RequiredArgsConstructor
public class AutoCategorizationService {

    private final RuleRepository ruleRepository;

    public void apply(TransactionEntity transaction) {
        List<Rule> rules = ruleRepository.findByBusinessIdOrderByCreatedAtDesc(transaction.getBusiness().getId());
        String counterparty = normalize(transaction.getCounterparty());
        log.debug("Auto-categorization started: businessId={}, rulesCount={}, counterparty={}",
                transaction.getBusiness().getId(), rules.size(), counterparty);
        if (counterparty == null) {
            transaction.setStatus(TransactionStatus.PENDING);
            log.debug("Auto-categorization skipped due to blank counterparty");
            return;
        }

        for (Rule rule : rules) {
            if (matches(rule, counterparty)) {
                transaction.setCategory(rule.getCategory());
                transaction.setStatus(Boolean.TRUE.equals(rule.getAutoConfirm())
                        ? TransactionStatus.CONFIRMED
                        : TransactionStatus.PENDING);
                log.debug("Auto-categorization matched: ruleId={}, categoryId={}, resultingStatus={}",
                        rule.getId(),
                        rule.getCategory() == null ? null : rule.getCategory().getId(),
                        transaction.getStatus());
                return;
            }
        }

        transaction.setStatus(TransactionStatus.PENDING);
        log.debug("Auto-categorization completed with no match; status set to PENDING");
    }

    private boolean matches(Rule rule, String counterparty) {
        String keyword = normalize(rule.getKeyword());
        if (keyword == null) {
            return false;
        }

        if (rule.getMatchType() == RuleMatchType.EXACT) {
            return counterparty.equals(keyword);
        }

        return counterparty.contains(keyword);
    }

    private String normalize(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        return text.trim().toLowerCase(Locale.ROOT);
    }
}
