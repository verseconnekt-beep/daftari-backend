package com.dennis.pesa.repository;

import com.dennis.pesa.models.ReconciliationMatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReconciliationMatchRepository extends JpaRepository<ReconciliationMatch, Long> {
    List<ReconciliationMatch> findByReconciliationIdOrderByIdDesc(Long reconciliationId);
    Optional<ReconciliationMatch> findByIdAndReconciliationBusinessId(Long id, Long businessId);
}
