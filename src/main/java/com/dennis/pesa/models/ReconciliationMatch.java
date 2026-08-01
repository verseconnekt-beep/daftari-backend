package com.dennis.pesa.models;

import com.dennis.pesa.models.enums.ReconciliationMatchStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Entity
@Data
@Table(name = "reconciliation_matches")
public class ReconciliationMatch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reconciliation_id", nullable = false)
    private Reconciliation reconciliation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id")
    private TransactionEntity transaction;

    @Enumerated(EnumType.STRING)
    @Column(name = "match_status", nullable = false, length = 20)
    private ReconciliationMatchStatus matchStatus;

    @Column(name = "external_ref", length = 50)
    private String externalRef;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;
}
