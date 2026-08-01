package com.dennis.pesa.features.transactions.controller;

import com.dennis.pesa.features.onboarding.dto.MessageResponseDto;
import com.dennis.pesa.features.transactions.dto.*;
import com.dennis.pesa.features.transactions.service.TransactionService;
import com.dennis.pesa.models.enums.PaymentMethod;
import com.dennis.pesa.models.enums.TransactionStatus;
import com.dennis.pesa.models.enums.TransactionType;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/sms")
    public ResponseEntity<TransactionResponseDto> createFromSms(@Valid @RequestBody SmsTransactionRequestDto dto) {
        return ResponseEntity.ok(transactionService.createFromSms(dto));
    }

    @PostMapping("/sms/batch")
    public ResponseEntity<List<TransactionResponseDto>> createFromSmsBatch(@Valid @RequestBody SmsBatchRequestDto dto) {
        return ResponseEntity.ok(transactionService.createFromSmsBatch(dto));
    }

    @PostMapping
    public ResponseEntity<TransactionResponseDto> createManual(@Valid @RequestBody CreateTransactionRequestDto dto) {
        return ResponseEntity.ok(transactionService.createManual(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TransactionResponseDto> update(@PathVariable Long id, @RequestBody UpdateTransactionRequestDto dto) {
        return ResponseEntity.ok(transactionService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponseDto> delete(@PathVariable Long id) {
        return ResponseEntity.ok(transactionService.delete(id));
    }

    @GetMapping
    public ResponseEntity<Page<TransactionResponseDto>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate,
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) TransactionStatus status,
            @RequestParam(required = false) PaymentMethod paymentMethod,
            @RequestParam(required = false) String counterparty
    ) {
        return ResponseEntity.ok(transactionService.list(page, size, startDate, endDate, type, categoryId, status, paymentMethod, counterparty));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(transactionService.getById(id));
    }

    @PatchMapping("/{id}/categorize")
    public ResponseEntity<TransactionResponseDto> categorize(@PathVariable Long id, @Valid @RequestBody CategorizeTransactionRequestDto dto) {
        return ResponseEntity.ok(transactionService.categorize(id, dto));
    }

    @PatchMapping("/bulk-confirm")
    public ResponseEntity<MessageResponseDto> bulkConfirm(@Valid @RequestBody BulkConfirmRequestDto dto) {
        return ResponseEntity.ok(transactionService.bulkConfirm(dto));
    }

    @GetMapping("/pending")
    public ResponseEntity<List<TransactionResponseDto>> pending() {
        return ResponseEntity.ok(transactionService.pending());
    }

    @PostMapping("/{id}/split")
    public ResponseEntity<List<TransactionResponseDto>> split(@PathVariable Long id, @Valid @RequestBody SplitTransactionRequestDto dto) {
        return ResponseEntity.ok(transactionService.split(id, dto));
    }

    @GetMapping("/{id}/splits")
    public ResponseEntity<List<TransactionResponseDto>> getSplits(@PathVariable Long id) {
        return ResponseEntity.ok(transactionService.getSplits(id));
    }

    @GetMapping("/summary")
    public ResponseEntity<SummaryTotalsDto> summary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate
    ) {
        return ResponseEntity.ok(transactionService.summary(startDate, endDate));
    }

    @GetMapping("/by-category")
    public ResponseEntity<List<GroupAmountDto>> byCategory(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate
    ) {
        return ResponseEntity.ok(transactionService.byCategory(startDate, endDate));
    }

    @GetMapping("/by-counterparty")
    public ResponseEntity<List<GroupAmountDto>> byCounterparty(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return ResponseEntity.ok(transactionService.byCounterparty(startDate, endDate, limit));
    }

    @GetMapping("/monthly-trend")
    public ResponseEntity<List<MonthlyTrendDto>> monthlyTrend(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate
    ) {
        return ResponseEntity.ok(transactionService.monthlyTrend(startDate, endDate));
    }

    @GetMapping("/fees")
    public ResponseEntity<BigDecimal> fees(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate
    ) {
        return ResponseEntity.ok(transactionService.fees(startDate, endDate));
    }
}
