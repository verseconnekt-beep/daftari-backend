package com.dennis.pesa.repository;

import com.dennis.pesa.models.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByBusinessIdAndNameIgnoreCase(Long businessId, String name);
}
