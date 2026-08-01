package com.dennis.pesa.features.common;

import com.dennis.pesa.models.Business;
import com.dennis.pesa.models.UserEntity;
import com.dennis.pesa.repository.BusinessRepository;
import com.dennis.pesa.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BusinessAccessService {

    private final UserRepository userRepository;
    private final BusinessRepository businessRepository;

    public UserEntity requireCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null || authentication.getName().isBlank()) {
            throw new IllegalArgumentException("Unauthenticated request");
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("Authenticated user not found"));
    }

    public Business requireCurrentBusiness() {
        UserEntity user = requireCurrentUser();
        return businessRepository.findFirstByOwnerIdOrderByIdAsc(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("No business found for current user"));
    }
}
