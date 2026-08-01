package com.dennis.pesa.features.transactions.controller;

import com.dennis.pesa.features.onboarding.dto.MessageResponseDto;
import com.dennis.pesa.features.transactions.dto.RuleRequestDto;
import com.dennis.pesa.features.transactions.dto.RuleResponseDto;
import com.dennis.pesa.features.transactions.service.RuleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rules")
@RequiredArgsConstructor
public class RuleController {

    private final RuleService ruleService;

    @PostMapping
    public ResponseEntity<RuleResponseDto> create(@Valid @RequestBody RuleRequestDto dto) {
        return ResponseEntity.ok(ruleService.create(dto));
    }

    @GetMapping
    public ResponseEntity<List<RuleResponseDto>> list() {
        return ResponseEntity.ok(ruleService.list());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponseDto> delete(@PathVariable Long id) {
        ruleService.delete(id);
        return ResponseEntity.ok(new MessageResponseDto("Rule deleted successfully"));
    }
}
