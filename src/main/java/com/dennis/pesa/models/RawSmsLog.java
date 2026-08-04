package com.dennis.pesa.models;

import com.dennis.pesa.models.enums.RawSmsLogStatus;
import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;

@Entity
@Data
@Table(name = "raw_sms_logs")
public class RawSmsLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_id", nullable = false)
    private Business business;

    @Column(nullable = false, length = 50)
    private String sender = "MPESA";

    @Column(name = "raw_text", nullable = false)
    private String rawText;

    @Column(name = "unique_hash", nullable = false, unique = true, length = 64)
    private String uniqueHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RawSmsLogStatus status;

    @Column(name = "error_message")
    private String errorMessage;

    @Column(name = "sms_timestamp")
    private Instant smsTimestamp;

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
