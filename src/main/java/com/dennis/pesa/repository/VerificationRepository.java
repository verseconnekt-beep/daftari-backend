package com.dennis.pesa.repository;

import com.dennis.pesa.models.Verification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;

public interface VerificationRepository extends JpaRepository<Verification, Long> {
    Optional<Verification> findByPhoneNumberAndOtpAndExpiresAtAfter(String phoneNumber, String otp, Instant now);
    Optional<Verification> findByActionTokenAndExpiresAtAfter(String actionToken, Instant now);
    Optional<Verification> findTopByPhoneNumberAndTypeOrderByCreatedAtDesc(String phoneNumber, String type);
    void deleteByPhoneNumberAndType(String phoneNumber, String type);
    void deleteByPhoneNumber(String phoneNumber);
}
