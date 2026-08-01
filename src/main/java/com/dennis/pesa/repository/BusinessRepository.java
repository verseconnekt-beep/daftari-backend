package com.dennis.pesa.repository;

import com.dennis.pesa.models.Business;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BusinessRepository extends JpaRepository<Business, Long> {
    boolean existsByOwnerId(int ownerId);
    Optional<Business> findFirstByOwnerIdOrderByIdAsc(int ownerId);
}
