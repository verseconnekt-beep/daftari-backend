package com.dennis.pesa.features.common;

import com.dennis.pesa.models.Business;
import com.dennis.pesa.models.UserEntity;
import com.dennis.pesa.repository.BusinessRepository;
import com.dennis.pesa.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class BusinessAccessService {

    private final UserRepository userRepository;
    private final BusinessRepository businessRepository;

    public UserEntity requireCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null || authentication.getName().isBlank()) {
            log.warn("Unauthenticated request in BusinessAccessService.requireCurrentUser");
            throw new IllegalArgumentException("Unauthenticated request");
        }

        UserEntity user = userRepository.findByPhoneNumberOrEmail(authentication.getName(), authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("Authenticated user not found"));
        log.debug("Resolved current user: userId={}, phoneNumber={}", user.getId(), user.getPhoneNumber());
        return user;
    }

    public Business requireCurrentBusiness() {
        UserEntity user = requireCurrentUser();
        Business business = businessRepository.findFirstByOwnerIdOrderByIdAsc(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("No business found for current user"));
        log.debug("Resolved current business: businessId={}, ownerId={}", business.getId(), user.getId());
        return business;
    }
}
