package com.dennis.pesa.features.transactions.service;

import com.dennis.pesa.features.common.BusinessAccessService;
import com.dennis.pesa.features.onboarding.dto.MessageResponseDto;
import com.dennis.pesa.features.transactions.dto.*;
import com.dennis.pesa.features.transactions.service.parser.ParsedSmsTransaction;
import com.dennis.pesa.features.transactions.service.parser.SmsParserResolver;
import com.dennis.pesa.models.*;
import com.dennis.pesa.models.enums.*;
import com.dennis.pesa.repository.CategoryRepository;
import com.dennis.pesa.repository.TransactionRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final SmsParserResolver smsParserResolver;
    private final AutoCategorizationService autoCategorizationService;
    private final AccountingEngine accountingEngine;
    private final RuleService ruleService;
    private final BusinessAccessService businessAccessService;
    private final AuditLogService auditLogService;

    @Transactional
    public TransactionResponseDto createFromSms(SmsTransactionRequestDto dto) {
        Business business = businessAccessService.requireCurrentBusiness();
        UserEntity user = businessAccessService.requireCurrentUser();
        log.info("Create transaction from SMS started: businessId={}, userId={}, paymentMethod={}",
                business.getId(), user.getId(), dto.getPaymentMethod());

        ParsedSmsTransaction parsed = smsParserResolver.resolve(dto.getPaymentMethod()).parse(dto);
        TransactionEntity transaction = new TransactionEntity();
        transaction.setBusiness(business);
        transaction.setType(parsed.getType());
        transaction.setAmount(parsed.getAmount());
        transaction.setFee(parsed.getFee() == null ? BigDecimal.ZERO : parsed.getFee());
        transaction.setCounterparty(parsed.getCounterparty());
        transaction.setPaymentMethod(parsed.getPaymentMethod());
        transaction.setTransactionDate(parsed.getTransactionDate() == null ? Instant.now() : parsed.getTransactionDate());
        transaction.setIsManual(Boolean.FALSE);
        transaction.setSmsRaw(parsed.getRawMessage());
        transaction.setMpesaCode(parsed.getMpesaCode());

        autoCategorizationService.apply(transaction);
        TransactionEntity saved = transactionRepository.save(transaction);

        if (saved.getStatus() == TransactionStatus.CONFIRMED) {
            accountingEngine.createEntriesForConfirmedTransaction(saved);
        }

        auditLogService.log(business, user, "Transaction", saved.getId(), AuditAction.CREATE,
                Map.of("source", "SMS", "status", saved.getStatus().name()));

        log.info("Create transaction from SMS completed: transactionId={}, status={}",
                saved.getId(), saved.getStatus());

        return toDto(saved);
    }

    @Transactional
    public List<TransactionResponseDto> createFromSmsBatch(SmsBatchRequestDto dto) {
        int total = dto.getTransactions() == null ? 0 : dto.getTransactions().size();
        log.info("Create transactions from SMS batch started: count={}", total);
        List<TransactionResponseDto> responses = new ArrayList<>();
        for (SmsTransactionRequestDto request : dto.getTransactions()) {
            responses.add(createFromSms(request));
        }
        log.info("Create transactions from SMS batch completed: count={}", responses.size());
        return responses;
    }

    @Transactional
    public TransactionResponseDto createManual(CreateTransactionRequestDto dto) {
        Business business = businessAccessService.requireCurrentBusiness();
        UserEntity user = businessAccessService.requireCurrentUser();
        log.info("Manual transaction creation started: businessId={}, userId={}, type={}, amount={}",
                business.getId(), user.getId(), dto.getType(), dto.getAmount());

        TransactionEntity transaction = new TransactionEntity();
        transaction.setBusiness(business);
        transaction.setType(dto.getType());
        transaction.setAmount(dto.getAmount());
        transaction.setFee(dto.getFee() == null ? BigDecimal.ZERO : dto.getFee());
        transaction.setCounterparty(dto.getCounterparty());
        transaction.setPaymentMethod(dto.getPaymentMethod());
        transaction.setTransactionDate(dto.getTransactionDate() == null ? Instant.now() : dto.getTransactionDate());
        transaction.setIsManual(Boolean.TRUE);
        transaction.setNotes(dto.getNotes());
        transaction.setMpesaCode(dto.getMpesaCode());

        if (dto.getCategoryId() != null) {
            Category category = getBusinessCategory(dto.getCategoryId(), business.getId());
            transaction.setCategory(category);
            transaction.setStatus(TransactionStatus.CONFIRMED);
        } else {
            transaction.setStatus(TransactionStatus.PENDING);
        }

        TransactionEntity saved = transactionRepository.save(transaction);
        if (saved.getStatus() == TransactionStatus.CONFIRMED) {
            accountingEngine.createEntriesForConfirmedTransaction(saved);
        }

        auditLogService.log(business, user, "Transaction", saved.getId(), AuditAction.CREATE,
                Map.of("source", "MANUAL", "status", saved.getStatus().name()));

        log.info("Manual transaction created: transactionId={}, status={}", saved.getId(), saved.getStatus());

        return toDto(saved);
    }

    @Transactional
    public TransactionResponseDto update(Long id, UpdateTransactionRequestDto dto) {
        Business business = businessAccessService.requireCurrentBusiness();
        UserEntity user = businessAccessService.requireCurrentUser();
        log.info("Transaction update started: businessId={}, userId={}, transactionId={}",
                business.getId(), user.getId(), id);
        TransactionEntity transaction = getBusinessTransaction(id, business.getId());

        Map<String, Object> changes = new HashMap<>();
        if (dto.getType() != null) {
            transaction.setType(dto.getType());
            changes.put("type", dto.getType().name());
        }
        if (dto.getAmount() != null) {
            transaction.setAmount(dto.getAmount());
            changes.put("amount", dto.getAmount());
        }
        if (dto.getFee() != null) {
            transaction.setFee(dto.getFee());
            changes.put("fee", dto.getFee());
        }
        if (dto.getCounterparty() != null) {
            transaction.setCounterparty(dto.getCounterparty());
            changes.put("counterparty", dto.getCounterparty());
        }
        if (dto.getCategoryId() != null) {
            Category category = getBusinessCategory(dto.getCategoryId(), business.getId());
            transaction.setCategory(category);
            changes.put("categoryId", dto.getCategoryId());
            if (transaction.getStatus() == TransactionStatus.PENDING) {
                transaction.setStatus(TransactionStatus.CONFIRMED);
            }
        }
        if (dto.getPaymentMethod() != null) {
            transaction.setPaymentMethod(dto.getPaymentMethod());
            changes.put("paymentMethod", dto.getPaymentMethod().name());
        }
        if (dto.getTransactionDate() != null) {
            transaction.setTransactionDate(dto.getTransactionDate());
            changes.put("transactionDate", dto.getTransactionDate());
        }
        if (dto.getNotes() != null) {
            transaction.setNotes(dto.getNotes());
            changes.put("notes", dto.getNotes());
        }
        if (dto.getMpesaCode() != null) {
            transaction.setMpesaCode(dto.getMpesaCode());
            changes.put("mpesaCode", dto.getMpesaCode());
        }

        TransactionEntity saved = transactionRepository.save(transaction);
        if (saved.getStatus() == TransactionStatus.CONFIRMED) {
            accountingEngine.createEntriesForConfirmedTransaction(saved);
        }

        auditLogService.log(business, user, "Transaction", saved.getId(), AuditAction.UPDATE, changes);
        log.info("Transaction updated: transactionId={}, changedFields={}, status={}",
                saved.getId(), changes.keySet(), saved.getStatus());
        return toDto(saved);
    }

    @Transactional
    public MessageResponseDto delete(Long id) {
        Business business = businessAccessService.requireCurrentBusiness();
        UserEntity user = businessAccessService.requireCurrentUser();
        log.info("Transaction delete started: businessId={}, userId={}, transactionId={}",
                business.getId(), user.getId(), id);
        TransactionEntity transaction = getBusinessTransaction(id, business.getId());

        auditLogService.log(
                business,
                user,
                "Transaction",
                transaction.getId(),
                AuditAction.DELETE,
                Map.of(
                        "type", transaction.getType().name(),
                        "amount", transaction.getAmount(),
                        "status", transaction.getStatus().name()
                )
        );

        transactionRepository.delete(transaction);
        log.info("Transaction deleted: transactionId={}", transaction.getId());
        return new MessageResponseDto("Transaction deleted successfully");
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponseDto> list(
            int page,
            int size,
            Instant startDate,
            Instant endDate,
            TransactionType type,
            Long categoryId,
            TransactionStatus status,
            PaymentMethod paymentMethod,
            String counterparty
    ) {
        Business business = businessAccessService.requireCurrentBusiness();
        log.debug("Transaction list requested: businessId={}, page={}, size={}, type={}, categoryId={}, status={}, paymentMethod={}",
                business.getId(), page, size, type, categoryId, status, paymentMethod);
        Pageable pageable = PageRequest.of(page, size);

        Specification<TransactionEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("business").get("id"), business.getId()));

            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("transactionDate"), startDate));
            }
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("transactionDate"), endDate));
            }
            if (type != null) {
                predicates.add(cb.equal(root.get("type"), type));
            }
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (paymentMethod != null) {
                predicates.add(cb.equal(root.get("paymentMethod"), paymentMethod));
            }
            if (counterparty != null && !counterparty.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("counterparty")), "%" + counterparty.toLowerCase(Locale.ROOT) + "%"));
            }

            query.orderBy(cb.desc(root.get("transactionDate")));
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return transactionRepository.findAll(spec, pageable).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public TransactionResponseDto getById(Long id) {
        Business business = businessAccessService.requireCurrentBusiness();
        log.debug("Transaction getById requested: businessId={}, transactionId={}", business.getId(), id);
        return toDto(getBusinessTransaction(id, business.getId()));
    }

    @Transactional
    public TransactionResponseDto categorize(Long id, CategorizeTransactionRequestDto dto) {
        Business business = businessAccessService.requireCurrentBusiness();
        log.info("Transaction categorization started: businessId={}, transactionId={}, categoryId={}",
                business.getId(), id, dto.getCategoryId());
        TransactionEntity transaction = getBusinessTransaction(id, business.getId());
        Category category = getBusinessCategory(dto.getCategoryId(), business.getId());

        transaction.setCategory(category);
        transaction.setStatus(TransactionStatus.CONFIRMED);
        TransactionEntity saved = transactionRepository.save(transaction);
        accountingEngine.createEntriesForConfirmedTransaction(saved);

        if (Boolean.TRUE.equals(dto.getAlwaysUseRule())) {
            String keyword = dto.getKeyword();
            if (keyword == null || keyword.isBlank()) {
                keyword = saved.getCounterparty();
            }

            ruleService.createOrUpdate(
                    keyword,
                    dto.getCategoryId(),
                    Boolean.TRUE.equals(dto.getAutoConfirmRule()),
                    dto.getMatchType()
            );
            log.debug("Categorization rule upserted from transaction: transactionId={}, keyword={}", saved.getId(), keyword);
        }

        log.info("Transaction categorized: transactionId={}, status={}", saved.getId(), saved.getStatus());
        return toDto(saved);
    }

    @Transactional
    public MessageResponseDto bulkConfirm(BulkConfirmRequestDto dto) {
        Business business = businessAccessService.requireCurrentBusiness();
        log.info("Bulk confirm started: businessId={}, requestedIds={}", business.getId(), dto.getTransactionIds().size());
        List<TransactionEntity> transactions = transactionRepository.findByIdInAndBusinessId(dto.getTransactionIds(), business.getId());

        int confirmedCount = 0;
        for (TransactionEntity transaction : transactions) {
            if (transaction.getStatus() == TransactionStatus.PENDING && transaction.getCategory() != null) {
                transaction.setStatus(TransactionStatus.CONFIRMED);
                transactionRepository.save(transaction);
                accountingEngine.createEntriesForConfirmedTransaction(transaction);
                confirmedCount++;
            }
        }

        log.info("Bulk confirm completed: businessId={}, confirmedCount={}", business.getId(), confirmedCount);
        return new MessageResponseDto("Confirmed " + confirmedCount + " transaction(s)");
    }

    @Transactional(readOnly = true)
    public List<TransactionResponseDto> pending() {
        Business business = businessAccessService.requireCurrentBusiness();
        log.debug("Pending transactions requested: businessId={}", business.getId());
        return transactionRepository
                .findByBusinessIdAndStatusOrderByTransactionDateDesc(business.getId(), TransactionStatus.PENDING)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public List<TransactionResponseDto> split(Long parentId, SplitTransactionRequestDto dto) {
        Business business = businessAccessService.requireCurrentBusiness();
        log.info("Transaction split started: businessId={}, parentId={}, splitCount={}",
                business.getId(), parentId, dto.getSplits().size());
        TransactionEntity parent = getBusinessTransaction(parentId, business.getId());

        if (parent.getParentSplit() != null) {
            throw new IllegalArgumentException("Cannot split a split child transaction");
        }

        BigDecimal splitTotal = dto.getSplits().stream()
                .map(SplitItemDto::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (splitTotal.compareTo(parent.getAmount()) != 0) {
            throw new IllegalArgumentException("Split total must equal parent transaction amount");
        }

        List<TransactionResponseDto> children = new ArrayList<>();
        for (SplitItemDto item : dto.getSplits()) {
            Category category = getBusinessCategory(item.getCategoryId(), business.getId());

            TransactionEntity child = new TransactionEntity();
            child.setBusiness(parent.getBusiness());
            child.setType(parent.getType());
            child.setAmount(item.getAmount());
            child.setFee(BigDecimal.ZERO);
            child.setCounterparty(item.getCounterparty() == null ? parent.getCounterparty() : item.getCounterparty());
            child.setCategory(category);
            child.setPaymentMethod(parent.getPaymentMethod());
            child.setTransactionDate(parent.getTransactionDate());
            child.setStatus(TransactionStatus.CONFIRMED);
            child.setIsManual(parent.getIsManual());
            child.setNotes(item.getNotes());
            child.setMpesaCode(parent.getMpesaCode());
            child.setParentSplit(parent);

            TransactionEntity savedChild = transactionRepository.save(child);
            accountingEngine.createEntriesForConfirmedTransaction(savedChild);
            children.add(toDto(savedChild));
        }

        parent.setStatus(TransactionStatus.SPLIT);
        transactionRepository.save(parent);
        log.info("Transaction split completed: parentId={}, childrenCreated={}", parent.getId(), children.size());
        return children;
    }

    @Transactional(readOnly = true)
    public List<TransactionResponseDto> getSplits(Long parentId) {
        Business business = businessAccessService.requireCurrentBusiness();
        log.debug("Split list requested: businessId={}, parentId={}", business.getId(), parentId);
        TransactionEntity parent = getBusinessTransaction(parentId, business.getId());
        return transactionRepository.findByParentSplitIdOrderByTransactionDateAsc(parent.getId())
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public SummaryTotalsDto summary(Instant startDate, Instant endDate) {
        log.debug("Summary requested: startDate={}, endDate={}", startDate, endDate);
        List<TransactionEntity> transactions = loadForPeriod(startDate, endDate);
        BigDecimal totalIn = transactions.stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .map(TransactionEntity::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalOut = transactions.stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .map(TransactionEntity::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return SummaryTotalsDto.builder().totalIn(totalIn).totalOut(totalOut).net(totalIn.subtract(totalOut)).build();
    }

    @Transactional(readOnly = true)
    public List<GroupAmountDto> byCategory(Instant startDate, Instant endDate) {
        log.debug("By-category requested: startDate={}, endDate={}", startDate, endDate);
        List<TransactionEntity> transactions = loadForPeriod(startDate, endDate);
        Map<String, BigDecimal> grouped = new LinkedHashMap<>();
        for (TransactionEntity t : transactions) {
            String key = t.getCategory() == null ? "Uncategorized" : t.getCategory().getName();
            grouped.merge(key, t.getAmount(), BigDecimal::add);
        }
        return grouped.entrySet().stream().map(e -> GroupAmountDto.builder().key(e.getKey()).amount(e.getValue()).build()).toList();
    }

    @Transactional(readOnly = true)
    public List<GroupAmountDto> byCounterparty(Instant startDate, Instant endDate, int limit) {
        log.debug("By-counterparty requested: startDate={}, endDate={}, limit={}", startDate, endDate, limit);
        List<TransactionEntity> transactions = loadForPeriod(startDate, endDate);
        Map<String, BigDecimal> grouped = new HashMap<>();
        for (TransactionEntity t : transactions) {
            String key = (t.getCounterparty() == null || t.getCounterparty().isBlank()) ? "Unknown" : t.getCounterparty();
            grouped.merge(key, t.getAmount(), BigDecimal::add);
        }
        return grouped.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(limit)
                .map(e -> GroupAmountDto.builder().key(e.getKey()).amount(e.getValue()).build())
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MonthlyTrendDto> monthlyTrend(Instant startDate, Instant endDate) {
        log.debug("Monthly trend requested: startDate={}, endDate={}", startDate, endDate);
        List<TransactionEntity> transactions = loadForPeriod(startDate, endDate);
        Map<String, BigDecimal> income = new TreeMap<>();
        Map<String, BigDecimal> expense = new TreeMap<>();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
        for (TransactionEntity t : transactions) {
            String month = formatter.format(LocalDate.ofInstant(t.getTransactionDate(), ZoneOffset.UTC));
            if (t.getType() == TransactionType.INCOME) {
                income.merge(month, t.getAmount(), BigDecimal::add);
            } else {
                expense.merge(month, t.getAmount(), BigDecimal::add);
            }
        }

        Set<String> months = new TreeSet<>();
        months.addAll(income.keySet());
        months.addAll(expense.keySet());

        List<MonthlyTrendDto> result = new ArrayList<>();
        for (String month : months) {
            result.add(MonthlyTrendDto.builder()
                    .month(month)
                    .income(income.getOrDefault(month, BigDecimal.ZERO))
                    .expense(expense.getOrDefault(month, BigDecimal.ZERO))
                    .build());
        }
        return result;
    }

    @Transactional(readOnly = true)
    public BigDecimal fees(Instant startDate, Instant endDate) {
        log.debug("Fees requested: startDate={}, endDate={}", startDate, endDate);
        return loadForPeriod(startDate, endDate).stream()
                .map(t -> t.getFee() == null ? BigDecimal.ZERO : t.getFee())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<TransactionEntity> loadForPeriod(Instant startDate, Instant endDate) {
        Business business = businessAccessService.requireCurrentBusiness();
        Specification<TransactionEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("business").get("id"), business.getId()));
            predicates.add(cb.equal(root.get("status"), TransactionStatus.CONFIRMED));
            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("transactionDate"), startDate));
            }
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("transactionDate"), endDate));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return transactionRepository.findAll(spec);
    }

    private TransactionEntity getBusinessTransaction(Long id, Long businessId) {
        return transactionRepository.findByIdAndBusinessId(id, businessId)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
    }

    private Category getBusinessCategory(Long categoryId, Long businessId) {
        return categoryRepository.findByIdAndBusinessId(categoryId, businessId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
    }

    private TransactionResponseDto toDto(TransactionEntity transaction) {
        return TransactionResponseDto.builder()
                .id(transaction.getId())
                .type(transaction.getType())
                .amount(transaction.getAmount())
                .fee(transaction.getFee())
                .counterparty(transaction.getCounterparty())
                .categoryId(transaction.getCategory() == null ? null : transaction.getCategory().getId())
                .categoryName(transaction.getCategory() == null ? null : transaction.getCategory().getName())
                .paymentMethod(transaction.getPaymentMethod())
                .transactionDate(transaction.getTransactionDate())
                .status(transaction.getStatus())
                .isManual(transaction.getIsManual())
                .mpesaCode(transaction.getMpesaCode())
                .notes(transaction.getNotes())
                .parentSplitId(transaction.getParentSplit() == null ? null : transaction.getParentSplit().getId())
                .journalEntryId(transaction.getJournalEntryId())
                .createdAt(transaction.getCreatedAt())
                .updatedAt(transaction.getUpdatedAt())
                .build();
    }
}
