package com.dennis.pesa.models;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Data
@Table(name = "businesses")
public class Business {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private UserEntity owner;

    @Column(name = "business_name", nullable = false, length = 100)
    private String businessName;

    @Column(name = "business_type", length = 50)
    private String businessType;

    @Column(nullable = false, length = 3)
    private String currency = "KES";

    @Column(name = "tax_enabled", nullable = false)
    private Boolean taxEnabled = Boolean.FALSE;

    @Column(name = "tax_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal taxRate = new BigDecimal("16.00");

    @Column(name = "mpesa_enabled", nullable = false)
    private Boolean mpesaEnabled = Boolean.TRUE;

    @Column(name = "bank_sms_enabled", nullable = false)
    private Boolean bankSmsEnabled = Boolean.TRUE;

    @Column(name = "cash_enabled", nullable = false)
    private Boolean cashEnabled = Boolean.TRUE;

    @Column(name = "backup_enabled", nullable = false)
    private Boolean backupEnabled = Boolean.TRUE;

    @Column(name = "backup_encryption_key", length = 255)
    private String backupEncryptionKey;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    public void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
