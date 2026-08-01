package com.dennis.pesa.repository;

import com.dennis.pesa.models.Verification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

public interface VerificationRepository extends JpaRepository<Verification, Long> {
    Optional<Verification> findByEmailAndOtpAndExpiresAtAfter(String email, String otp, Instant now);
    Optional<Verification> findByActionTokenAndExpiresAtAfter(String actionToken, Instant now);
    Optional<Verification> findTopByEmailAndTypeOrderByCreatedAtDesc(String email, String type);
    void deleteByEmailAndType(String email, String type);
    void deleteByEmail(String email);
}
