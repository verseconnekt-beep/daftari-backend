package com.dennis.pesa.features.transactions.service;

import com.dennis.pesa.features.common.BusinessAccessService;
import com.dennis.pesa.features.transactions.dto.RuleRequestDto;
import com.dennis.pesa.features.transactions.dto.RuleResponseDto;
import com.dennis.pesa.models.Business;
import com.dennis.pesa.models.Category;
import com.dennis.pesa.models.Rule;
import com.dennis.pesa.repository.CategoryRepository;
import com.dennis.pesa.repository.RuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class RuleService {

    private final RuleRepository ruleRepository;
    private final CategoryRepository categoryRepository;
    private final BusinessAccessService businessAccessService;

    @Transactional
    public RuleResponseDto create(RuleRequestDto dto) {
        Business business = businessAccessService.requireCurrentBusiness();
        log.info("Rule creation requested: businessId={}, categoryId={}, keyword={}",
                business.getId(), dto.getCategoryId(), dto.getKeyword());
        Category category = categoryRepository.findByIdAndBusinessId(dto.getCategoryId(), business.getId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        Rule rule = new Rule();
        rule.setBusiness(business);
        rule.setKeyword(dto.getKeyword().trim());
        rule.setCategory(category);
        rule.setAutoConfirm(Boolean.TRUE.equals(dto.getAutoConfirm()));
        rule.setMatchType(dto.getMatchType());

        Rule saved = ruleRepository.save(rule);
        log.info("Rule created: ruleId={}, businessId={}", saved.getId(), business.getId());
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<RuleResponseDto> list() {
        Business business = businessAccessService.requireCurrentBusiness();
        log.debug("Rules list requested: businessId={}", business.getId());
        return ruleRepository.findByBusinessIdOrderByCreatedAtDesc(business.getId()).stream().map(this::toDto).toList();
    }

    @Transactional
    public void delete(Long id) {
        Business business = businessAccessService.requireCurrentBusiness();
        log.info("Rule delete requested: businessId={}, ruleId={}", business.getId(), id);
        Rule rule = ruleRepository.findByIdAndBusinessId(id, business.getId())
                .orElseThrow(() -> new IllegalArgumentException("Rule not found"));
        ruleRepository.delete(rule);
        log.info("Rule deleted: ruleId={}, businessId={}", rule.getId(), business.getId());
    }

    @Transactional
    public void createOrUpdate(String keyword, Long categoryId, boolean autoConfirm, com.dennis.pesa.models.enums.RuleMatchType matchType) {
        if (keyword == null || keyword.isBlank()) {
            log.debug("Rule createOrUpdate skipped due to blank keyword");
            return;
        }

        Business business = businessAccessService.requireCurrentBusiness();
        log.debug("Rule createOrUpdate requested: businessId={}, categoryId={}, keyword={}, matchType={}",
                business.getId(), categoryId, keyword, matchType);
        Category category = categoryRepository.findByIdAndBusinessId(categoryId, business.getId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        List<Rule> existing = ruleRepository.findByBusinessIdOrderByCreatedAtDesc(business.getId());
        Rule matched = existing.stream()
                .filter(r -> r.getKeyword().equalsIgnoreCase(keyword.trim()))
                .findFirst()
                .orElse(null);

        if (matched == null) {
            matched = new Rule();
            matched.setBusiness(business);
            matched.setKeyword(keyword.trim());
        }

        matched.setCategory(category);
        matched.setAutoConfirm(autoConfirm);
        matched.setMatchType(matchType);
        Rule saved = ruleRepository.save(matched);
        log.debug("Rule createOrUpdate completed: ruleId={}, businessId={}", saved.getId(), business.getId());
    }

    private RuleResponseDto toDto(Rule rule) {
        return RuleResponseDto.builder()
                .id(rule.getId())
                .keyword(rule.getKeyword())
                .categoryId(rule.getCategory().getId())
                .categoryName(rule.getCategory().getName())
                .autoConfirm(rule.getAutoConfirm())
                .matchType(rule.getMatchType())
                .createdAt(rule.getCreatedAt())
                .build();
    }
}
