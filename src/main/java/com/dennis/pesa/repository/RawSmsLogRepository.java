package com.dennis.pesa.repository;

import com.dennis.pesa.models.RawSmsLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RawSmsLogRepository extends JpaRepository<RawSmsLog, Long> {
    Optional<RawSmsLog> findByUniqueHash(String uniqueHash);
}
