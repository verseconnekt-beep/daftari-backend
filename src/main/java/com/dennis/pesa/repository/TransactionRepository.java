package com.dennis.pesa.repository;

import com.dennis.pesa.models.TransactionEntity;
import com.dennis.pesa.models.enums.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<TransactionEntity, Long>, JpaSpecificationExecutor<TransactionEntity> {
    Optional<TransactionEntity> findByIdAndBusinessId(Long id, Long businessId);
    List<TransactionEntity> findByBusinessIdAndStatusOrderByTransactionDateDesc(Long businessId, TransactionStatus status);
    List<TransactionEntity> findByParentSplitIdOrderByTransactionDateAsc(Long parentId);
    List<TransactionEntity> findByIdInAndBusinessId(List<Long> ids, Long businessId);
}
