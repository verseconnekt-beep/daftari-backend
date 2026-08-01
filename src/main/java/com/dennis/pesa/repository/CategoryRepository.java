package com.dennis.pesa.repository;

import com.dennis.pesa.models.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findByIdAndBusinessId(Long id, Long businessId);
}
