package com.dennis.pesa.repository;

import com.dennis.pesa.models.Reconciliation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReconciliationRepository extends JpaRepository<Reconciliation, Long> {
    Optional<Reconciliation> findByIdAndBusinessId(Long id, Long businessId);
}
