package com.dennis.pesa.features.transactions.service;

import com.dennis.pesa.features.common.BusinessAccessService;
import com.dennis.pesa.features.transactions.dto.*;
import com.dennis.pesa.models.Business;
import com.dennis.pesa.models.Reconciliation;
import com.dennis.pesa.models.ReconciliationMatch;
import com.dennis.pesa.models.TransactionEntity;
import com.dennis.pesa.models.enums.ReconciliationMatchStatus;
import com.dennis.pesa.repository.ReconciliationMatchRepository;
import com.dennis.pesa.repository.ReconciliationRepository;
import com.dennis.pesa.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ReconciliationService {

    private final ReconciliationRepository reconciliationRepository;
    private final ReconciliationMatchRepository reconciliationMatchRepository;
    private final TransactionRepository transactionRepository;
    private final BusinessAccessService businessAccessService;

    @Transactional
    public ReconciliationResponseDto start(ReconciliationStartRequestDto dto) {
        Business business = businessAccessService.requireCurrentBusiness();
        log.info("Reconciliation start requested: businessId={}, accountType={}, statementDate={}",
                business.getId(), dto.getAccountType(), dto.getStatementDate());

        Reconciliation reconciliation = new Reconciliation();
        reconciliation.setBusiness(business);
        reconciliation.setAccountType(dto.getAccountType());
        reconciliation.setStatementDate(dto.getStatementDate());
        reconciliation.setStatementBalance(dto.getStatementBalance());
        reconciliation.setIsCompleted(Boolean.FALSE);

        Reconciliation saved = reconciliationRepository.save(reconciliation);
        log.info("Reconciliation created: reconciliationId={}, businessId={}", saved.getId(), business.getId());
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<ReconciliationMatchResponseDto> matches(Long reconciliationId) {
        Business business = businessAccessService.requireCurrentBusiness();
        log.debug("Reconciliation matches requested: businessId={}, reconciliationId={}", business.getId(), reconciliationId);
        Reconciliation reconciliation = reconciliationRepository.findByIdAndBusinessId(reconciliationId, business.getId())
                .orElseThrow(() -> new IllegalArgumentException("Reconciliation not found"));

        return reconciliationMatchRepository.findByReconciliationIdOrderByIdDesc(reconciliation.getId())
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public ReconciliationMatchResponseDto updateMatch(Long matchId, ReconciliationMatchUpdateRequestDto dto) {
        Business business = businessAccessService.requireCurrentBusiness();
        log.info("Reconciliation match update requested: businessId={}, matchId={}, status={}",
                business.getId(), matchId, dto.getMatchStatus());
        ReconciliationMatch match = reconciliationMatchRepository.findByIdAndReconciliationBusinessId(matchId, business.getId())
                .orElseThrow(() -> new IllegalArgumentException("Reconciliation match not found"));

        if (dto.getTransactionId() != null) {
            TransactionEntity transaction = transactionRepository.findByIdAndBusinessId(dto.getTransactionId(), business.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
            match.setTransaction(transaction);
        } else if (dto.getMatchStatus() == ReconciliationMatchStatus.UNMATCHED) {
            match.setTransaction(null);
        }

        match.setMatchStatus(dto.getMatchStatus());
        if (dto.getExternalRef() != null) {
            match.setExternalRef(dto.getExternalRef());
        }
        if (dto.getAmount() != null) {
            match.setAmount(dto.getAmount());
        }

        ReconciliationMatch saved = reconciliationMatchRepository.save(match);
        log.info("Reconciliation match updated: matchId={}, status={}, transactionId={}",
                saved.getId(), saved.getMatchStatus(), saved.getTransaction() == null ? null : saved.getTransaction().getId());
        return toDto(saved);
    }

    private ReconciliationResponseDto toDto(Reconciliation reconciliation) {
        return ReconciliationResponseDto.builder()
                .id(reconciliation.getId())
                .accountType(reconciliation.getAccountType())
                .statementDate(reconciliation.getStatementDate())
                .statementBalance(reconciliation.getStatementBalance())
                .isCompleted(reconciliation.getIsCompleted())
                .createdAt(reconciliation.getCreatedAt())
                .build();
    }

    private ReconciliationMatchResponseDto toDto(ReconciliationMatch match) {
        return ReconciliationMatchResponseDto.builder()
                .id(match.getId())
                .reconciliationId(match.getReconciliation().getId())
                .transactionId(match.getTransaction() == null ? null : match.getTransaction().getId())
                .matchStatus(match.getMatchStatus())
                .externalRef(match.getExternalRef())
                .amount(match.getAmount())
                .build();
    }
}
