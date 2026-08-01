package com.dennis.pesa.repository;

import com.dennis.pesa.models.Rule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RuleRepository extends JpaRepository<Rule, Long> {
    List<Rule> findByBusinessIdOrderByCreatedAtDesc(Long businessId);
    Optional<Rule> findByIdAndBusinessId(Long id, Long businessId);
}
