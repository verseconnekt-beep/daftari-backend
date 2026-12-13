package com.dennis.pesa.features.onboarding.service;

import com.dennis.pesa.features.onboarding.dto.*;
import com.dennis.pesa.models.Business;
import com.dennis.pesa.models.Roles;
import com.dennis.pesa.models.UserEntity;
import com.dennis.pesa.models.Verification;
import com.dennis.pesa.repository.BusinessRepository;
import com.dennis.pesa.repository.RoleRepository;
import com.dennis.pesa.repository.UserRepository;
import com.dennis.pesa.repository.VerificationRepository;
import com.dennis.pesa.security.JWTGenerator;
import com.dennis.pesa.services.TiaraService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.Set;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthService {
    private static final int OTP_EXPIRY_MINUTES = 5;
    private static final int ACTION_TOKEN_EXPIRY_MINUTES = 15;

    private final UserRepository userRepository;
    private final BusinessRepository businessRepository;
    private final RoleRepository roleRepository;
    private final VerificationRepository verificationRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JWTGenerator jwtGenerator;
    private final TiaraService tiaraService;
    private final BusinessBootstrapService businessBootstrapService;

    @Transactional
    public MessageResponseDto register(RegisterRequestDto dto) {
        String phoneNumber = normalizePhone(dto.getPhoneNumber());
        List<String> paymentChannels = normalizePaymentChannels(dto.getPaymentChannels());
        log.info("Registration started: phoneNumber={}", phoneNumber);

        Roles role = roleRepository.findByName("VERIFIED USER")
                .orElseGet(() -> {
                    Roles newRole = new Roles();
                    newRole.setName("VERIFIED USER");
                    return roleRepository.save(newRole);
                });

        UserEntity user = userRepository.findByPhoneNumber(phoneNumber).orElse(null);

        if (user != null && hasPassword(user)) {
            throw new IllegalArgumentException("Phone number is already registered");
        }

        if (user == null) {
            user = new UserEntity();
            user.setPhoneNumber(phoneNumber);
            user.setRoles(List.of(role));
        }

        user.setEmail(phoneNumber);
        user.setPaymentChannel(String.join(",", paymentChannels));
        user.setPassword(null);
        user.setVerified(Boolean.FALSE);
        userRepository.save(user);

        businessBootstrapService.ensureDefaultBusinessSetup(user, dto.getBusinessName(), dto.getBusinessType(), paymentChannels);
        createAndSendOtp(phoneNumber, "REGISTER");

        return new MessageResponseDto("Registration started. Verification code sent to your phone number.");
    }

    @Transactional(readOnly = true)
    public AuthResponseDto login(LoginRequestDto dto) {
        String phoneNumber = normalizePhone(dto.getPhoneNumber());
        UserEntity user = userRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new IllegalArgumentException("Invalid login credentials"));

        if (!Boolean.TRUE.equals(user.getVerified())) {
            throw new IllegalArgumentException("Account is not verified. Verify OTP first.");
        }

        if (!hasPassword(user)) {
            throw new IllegalArgumentException("PIN not set. Verify phone number and set PIN first.");
        }

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(phoneNumber, dto.getPin())
        );

        return AuthResponseDto.builder()
                .accessToken(jwtGenerator.generateToken(authentication))
                .tokenType("Bearer")
                .phoneNumber(user.getPhoneNumber())
                .paymentChannels(resolvePaymentChannels(user))
                .verified(user.getVerified())
                .build();
    }

    @Transactional
    public MessageResponseDto forgotPassword(ForgotPasswordRequestDto dto) {
        String phoneNumber = normalizePhone(dto.getPhoneNumber());
        userRepository.findByPhoneNumber(phoneNumber).ifPresent(u -> createAndSendOtp(phoneNumber, "FORGOT_PASSWORD"));
        return new MessageResponseDto("If the phone number exists, a password reset verification code has been sent.");
    }

    @Transactional
    public MessageResponseDto resendOtp(ResendOtpRequestDto dto) {
        String phoneNumber = normalizePhone(dto.getPhoneNumber());
        String type = dto.getType();

        Verification existing = verificationRepository.findTopByPhoneNumberAndTypeOrderByCreatedAtDesc(phoneNumber, type)
                .orElseThrow(() -> new IllegalArgumentException("No pending verification found for this phone number and type"));

        String otp = generateOtp();
        existing.setOtp(otp);
        existing.setActionToken(null);
        existing.setExpiresAt(Instant.now().plus(OTP_EXPIRY_MINUTES, ChronoUnit.MINUTES));
        verificationRepository.save(existing);

        if ("FORGOT_PASSWORD".equals(type)) {
            tiaraService.sendPasswordResetOtp(phoneNumber, otp, OTP_EXPIRY_MINUTES);
        } else {
            tiaraService.sendOtp(phoneNumber, otp, OTP_EXPIRY_MINUTES);
        }

        return new MessageResponseDto("OTP resent successfully.");
    }

    @Transactional
    public VerifyOtpResponseDto verifyOtp(VerifyOtpRequestDto dto) {
        String phoneNumber = normalizePhone(dto.getPhoneNumber());
        Verification verification = verificationRepository
                .findByPhoneNumberAndOtpAndExpiresAtAfter(phoneNumber, dto.getOtp(), Instant.now())
                .filter(v -> dto.getType().equals(v.getType()))
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired OTP"));

        if ("REGISTER".equals(verification.getType())) {
            UserEntity user = userRepository.findByPhoneNumber(phoneNumber)
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));
            user.setVerified(Boolean.TRUE);
            userRepository.save(user);

            String registrationToken = UUID.randomUUID().toString();
            verification.setActionToken(registrationToken);
            verification.setOtp("000000");
            verification.setExpiresAt(Instant.now().plus(ACTION_TOKEN_EXPIRY_MINUTES, ChronoUnit.MINUTES));
            verificationRepository.save(verification);

            return VerifyOtpResponseDto.builder()
                    .nextStep("SET_PASSWORD")
                    .message("Phone number verified successfully. Set your PIN to continue.")
                    .registrationToken(registrationToken)
                    .build();
        }

        String resetToken = UUID.randomUUID().toString();
        verification.setActionToken(resetToken);
        verification.setOtp("000000");
        verification.setExpiresAt(Instant.now().plus(ACTION_TOKEN_EXPIRY_MINUTES, ChronoUnit.MINUTES));
        verificationRepository.save(verification);

        return VerifyOtpResponseDto.builder()
                .nextStep("RESET_PASSWORD")
                .message("OTP verified. Use reset token to set new PIN.")
                .resetToken(resetToken)
                .build();
    }

    @Transactional
    public AuthResponseDto setPassword(SetPasswordRequestDto dto) {
        if (!dto.getPin().equals(dto.getConfirmPin())) {
            throw new IllegalArgumentException("PINs do not match");
        }

        Verification verification = verificationRepository
                .findByActionTokenAndExpiresAtAfter(dto.getRegistrationToken(), Instant.now())
                .filter(v -> "REGISTER".equals(v.getType()))
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired registration token"));

        UserEntity user = userRepository.findByPhoneNumber(verification.getPhoneNumber())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setPassword(passwordEncoder.encode(dto.getPin()));
        user.setVerified(Boolean.TRUE);
        userRepository.save(user);
        verificationRepository.deleteByPhoneNumberAndType(verification.getPhoneNumber(), "REGISTER");

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                user.getPhoneNumber(),
                null,
                user.getRoles().stream().map(r -> new SimpleGrantedAuthority(r.getName())).toList()
        );

        return AuthResponseDto.builder()
                .accessToken(jwtGenerator.generateToken(authentication))
                .tokenType("Bearer")
                .phoneNumber(user.getPhoneNumber())
                .paymentChannels(resolvePaymentChannels(user))
                .verified(user.getVerified())
                .build();
    }

    @Transactional
    public MessageResponseDto resetPassword(ResetPasswordRequestDto dto) {
        if (!dto.getPin().equals(dto.getConfirmPin())) {
            throw new IllegalArgumentException("PINs do not match");
        }

        Verification verification = verificationRepository
                .findByActionTokenAndExpiresAtAfter(dto.getResetToken(), Instant.now())
                .filter(v -> "FORGOT_PASSWORD".equals(v.getType()))
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired reset token"));

        UserEntity user = userRepository.findByPhoneNumber(verification.getPhoneNumber())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setPassword(passwordEncoder.encode(dto.getPin()));
        userRepository.save(user);
        verificationRepository.deleteByPhoneNumberAndType(verification.getPhoneNumber(), "FORGOT_PASSWORD");

        return new MessageResponseDto("PIN reset successfully");
    }

    private void createAndSendOtp(String phoneNumber, String type) {
        verificationRepository.deleteByPhoneNumberAndType(phoneNumber, type);

        String otp = generateOtp();
        Verification verification = new Verification();
        verification.setPhoneNumber(phoneNumber);
        verification.setEmail(phoneNumber);
        verification.setType(type);
        verification.setOtp(otp);
        verification.setExpiresAt(Instant.now().plus(OTP_EXPIRY_MINUTES, ChronoUnit.MINUTES));
        verificationRepository.save(verification);

        if ("FORGOT_PASSWORD".equals(type)) {
            tiaraService.sendPasswordResetOtp(phoneNumber, otp, OTP_EXPIRY_MINUTES);
        } else {
            tiaraService.sendOtp(phoneNumber, otp, OTP_EXPIRY_MINUTES);
        }
    }

    private String normalizePhone(String rawPhone) {
        if (rawPhone == null || rawPhone.isBlank()) {
            throw new IllegalArgumentException("Phone number is required");
        }
        String digits = rawPhone.replaceAll("\\D", "");
        if (digits.length() < 9 || digits.length() > 15) {
            throw new IllegalArgumentException("Phone number is invalid");
        }
        return digits;
    }

    private List<String> normalizePaymentChannels(List<String> rawPaymentChannels) {
        if (rawPaymentChannels == null || rawPaymentChannels.isEmpty()) {
            throw new IllegalArgumentException("At least one payment channel is required");
        }

        List<String> normalized = rawPaymentChannels.stream()
                .map(ch -> ch == null ? "" : ch.trim().toUpperCase(Locale.ROOT))
                .filter(ch -> !ch.isBlank())
                .distinct()
                .toList();

        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("At least one payment channel is required");
        }

//        Set<String> allowed = Set.of("MPESA", "BANK_SMS", "CASH");
//        if (!allowed.containsAll(normalized)) {
//            throw new IllegalArgumentException("Payment channels must be from: MPESA, BANK_SMS, CASH");
//        }
        return normalized;
    }

    private List<String> resolvePaymentChannels(UserEntity user) {
        return businessRepository.findFirstByOwnerIdOrderByIdAsc(user.getId())
                .map(this::extractPaymentChannels)
                .orElseGet(() -> parseChannelsFromUser(user.getPaymentChannel()));
    }

    private List<String> extractPaymentChannels(Business business) {
        java.util.ArrayList<String> channels = new java.util.ArrayList<>();
        if (Boolean.TRUE.equals(business.getMpesaEnabled())) {
            channels.add("MPESA");
        }
        if (Boolean.TRUE.equals(business.getBankSmsEnabled())) {
            channels.add("BANK_SMS");
        }
        if (Boolean.TRUE.equals(business.getCashEnabled())) {
            channels.add("CASH");
        }
        return channels;
    }

    private List<String> parseChannelsFromUser(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return java.util.Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(v -> !v.isBlank())
                .distinct()
                .toList();
    }

    private boolean hasPassword(UserEntity user) {
        return user.getPassword() != null && !user.getPassword().isBlank();
    }

    private String generateOtp() {
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(6);
        for (int i = 0; i < 6; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
}
