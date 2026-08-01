package com.dennis.pesa.features.transactions.controller;

import com.dennis.pesa.features.transactions.dto.*;
import com.dennis.pesa.features.transactions.service.ReconciliationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reconciliation")
@RequiredArgsConstructor
public class ReconciliationController {

    private final ReconciliationService reconciliationService;

    @PostMapping("/start")
    public ResponseEntity<ReconciliationResponseDto> start(@Valid @RequestBody ReconciliationStartRequestDto dto) {
        return ResponseEntity.ok(reconciliationService.start(dto));
    }

    @GetMapping("/{id}/matches")
    public ResponseEntity<List<ReconciliationMatchResponseDto>> matches(@PathVariable Long id) {
        return ResponseEntity.ok(reconciliationService.matches(id));
    }

    @PatchMapping("/matches/{id}")
    public ResponseEntity<ReconciliationMatchResponseDto> updateMatch(
            @PathVariable Long id,
            @Valid @RequestBody ReconciliationMatchUpdateRequestDto dto
    ) {
        return ResponseEntity.ok(reconciliationService.updateMatch(id, dto));
    }
}
