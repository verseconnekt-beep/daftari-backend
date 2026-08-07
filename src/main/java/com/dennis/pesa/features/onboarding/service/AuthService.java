package com.dennis.pesa.features.onboarding.service;

import com.dennis.pesa.features.onboarding.dto.*;
import com.dennis.pesa.models.Roles;
import com.dennis.pesa.models.UserEntity;
import com.dennis.pesa.models.Verification;
import com.dennis.pesa.repository.RoleRepository;
import com.dennis.pesa.repository.UserRepository;
import com.dennis.pesa.repository.VerificationRepository;
import com.dennis.pesa.security.JWTGenerator;
import com.dennis.pesa.services.EmailService;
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

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthService {
    private static final int OTP_EXPIRY_MINUTES = 5;
    private static final int RESET_TOKEN_EXPIRY_MINUTES = 15;

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final VerificationRepository verificationRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JWTGenerator jwtGenerator;
    private final EmailService emailService;
    private final BusinessBootstrapService businessBootstrapService;

    @Transactional
    public MessageResponseDto register(RegisterRequestDto dto) {
        String email = normalizeEmail(dto.getEmail());
        log.info("Registration started: email={}", email);

        Roles role = roleRepository.findByName("VERIFIED USER")
                .orElseGet(() -> {
                    Roles newRole = new Roles();
                    newRole.setName("VERIFIED USER");
                    return roleRepository.save(newRole);
                });

        UserEntity user = userRepository.findByEmail(email).orElse(null);

        if (user != null && hasPassword(user)) {
            log.warn("Registration blocked: email already registered={}", email);
            throw new IllegalArgumentException("Email is already registered");
        }

        if (user == null) {
            user = new UserEntity();
            user.setEmail(email);
            user.setRoles(List.of(role));
        }

        user.setPassword(null);
        user.setVerified(Boolean.FALSE);
        userRepository.save(user);
        log.debug("User upserted for registration: userId={}, email={}", user.getId(), user.getEmail());

        businessBootstrapService.ensureDefaultBusinessSetup(user, dto.getBusinessName(), dto.getBusinessType());

        createAndSendOtp(email, "REGISTER");
        log.info("Registration OTP sent: email={}", email);
        return new MessageResponseDto("Registration started. Verification code sent to your email.");
    }

    @Transactional(readOnly = true)
    public AuthResponseDto login(LoginRequestDto dto) {
        String email = normalizeEmail(dto.getEmail());
        log.info("Login attempt: email={}", email);
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Invalid login credentials"));

        if (!Boolean.TRUE.equals(user.getVerified())) {
            throw new IllegalArgumentException("Account is not verified. Verify OTP first.");
        }

        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password not set. Verify your email and set your password first.");
        }

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, dto.getPassword())
        );

        log.info("Login successful: userId={}, email={}", user.getId(), email);

        return AuthResponseDto.builder()
                .accessToken(jwtGenerator.generateToken(authentication))
                .tokenType("Bearer")
                .email(user.getEmail())
                .verified(user.getVerified())
                .build();
    }

    @Transactional
    public MessageResponseDto forgotPassword(ForgotPasswordRequestDto dto) {
        String email = normalizeEmail(dto.getEmail());
        log.info("Forgot password requested: email={}", email);
        userRepository.findByEmail(email).ifPresent(u -> createAndSendOtp(email, "FORGOT_PASSWORD"));
        return new MessageResponseDto("If the email exists, a password reset verification code has been sent.");
    }

    @Transactional
    public MessageResponseDto resendOtp(ResendOtpRequestDto dto) {
        String email = normalizeEmail(dto.getEmail());
        String type = dto.getType();
        log.info("OTP resend requested: email={}, type={}", email, type);

        Verification existing = verificationRepository.findTopByEmailAndTypeOrderByCreatedAtDesc(email, type)
                .orElseThrow(() -> new IllegalArgumentException("No pending verification found for this email and type"));

        String otp = generateOtp();
        existing.setOtp(otp);
        existing.setActionToken(null);
        existing.setExpiresAt(Instant.now().plus(OTP_EXPIRY_MINUTES, ChronoUnit.MINUTES));
        verificationRepository.save(existing);

        emailService.sendOtpEmail(email, otp, OTP_EXPIRY_MINUTES, type);
        log.info("OTP resent: email={}, type={}", email, type);

        return new MessageResponseDto("OTP resent successfully.");
    }

    @Transactional
    public VerifyOtpResponseDto verifyOtp(VerifyOtpRequestDto dto) {
        String email = normalizeEmail(dto.getEmail());
        log.info("OTP verification requested: email={}, type={}", email, dto.getType());
        Verification verification = verificationRepository
                .findByEmailAndOtpAndExpiresAtAfter(email, dto.getOtp(), Instant.now())
                .filter(v -> dto.getType().equals(v.getType()))
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired OTP"));

        if ("REGISTER".equals(verification.getType())) {
            UserEntity user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));
            user.setVerified(Boolean.TRUE);
            userRepository.save(user);

            String registrationToken = UUID.randomUUID().toString();
            verification.setActionToken(registrationToken);
            verification.setOtp("000000");
            verification.setExpiresAt(Instant.now().plus(RESET_TOKEN_EXPIRY_MINUTES, ChronoUnit.MINUTES));
            verificationRepository.save(verification);
            log.info("Register OTP verified: email={}, nextStep=SET_PASSWORD", email);

            return VerifyOtpResponseDto.builder()
                    .nextStep("SET_PASSWORD")
                    .message("Email verified successfully. Set your password to continue.")
                    .registrationToken(registrationToken)
                    .build();
        }

        String resetToken = UUID.randomUUID().toString();
        verification.setActionToken(resetToken);
        verification.setOtp("000000");
        verification.setExpiresAt(Instant.now().plus(RESET_TOKEN_EXPIRY_MINUTES, ChronoUnit.MINUTES));
        verificationRepository.save(verification);
        log.info("Forgot password OTP verified: email={}, nextStep=RESET_PASSWORD", email);

        return VerifyOtpResponseDto.builder()
                .nextStep("RESET_PASSWORD")
                .message("OTP verified. Use reset token to set new password.")
                .resetToken(resetToken)
                .build();
    }

    @Transactional
    public AuthResponseDto setPassword(SetPasswordRequestDto dto) {
        log.info("Set password requested for registration token");
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }

        Verification verification = verificationRepository
                .findByActionTokenAndExpiresAtAfter(dto.getRegistrationToken(), Instant.now())
                .filter(v -> "REGISTER".equals(v.getType()))
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired registration token"));

        UserEntity user = userRepository.findByEmail(verification.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setVerified(Boolean.TRUE);
        userRepository.save(user);
        verificationRepository.deleteByEmailAndType(verification.getEmail(), "REGISTER");
        log.info("Password set completed: userId={}, email={}", user.getId(), user.getEmail());

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                user.getEmail(),
                null,
                user.getRoles().stream().map(r -> new SimpleGrantedAuthority(r.getName())).toList()
        );

        return AuthResponseDto.builder()
                .accessToken(jwtGenerator.generateToken(authentication))
                .tokenType("Bearer")
                .email(user.getEmail())
                .verified(user.getVerified())
                .build();
    }

    @Transactional
    public MessageResponseDto resetPassword(ResetPasswordRequestDto dto) {
        log.info("Reset password requested");
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }

        Verification verification = verificationRepository
                .findByActionTokenAndExpiresAtAfter(dto.getResetToken(), Instant.now())
                .filter(v -> "FORGOT_PASSWORD".equals(v.getType()))
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired reset token"));

        UserEntity user = userRepository.findByEmail(verification.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        userRepository.save(user);
        verificationRepository.deleteByEmailAndType(verification.getEmail(), "FORGOT_PASSWORD");
        log.info("Password reset completed: userId={}, email={}", user.getId(), user.getEmail());

        return new MessageResponseDto("Password reset successfully");
    }

    private void createAndSendOtp(String email, String type) {
        verificationRepository.deleteByEmailAndType(email, type);

        String otp = generateOtp();
        Verification verification = new Verification();
        verification.setEmail(email);
        verification.setType(type);
        verification.setOtp(otp);
        verification.setExpiresAt(Instant.now().plus(OTP_EXPIRY_MINUTES, ChronoUnit.MINUTES));
        verificationRepository.save(verification);

        emailService.sendOtpEmail(email, otp, OTP_EXPIRY_MINUTES, type);
        log.debug("OTP created and email dispatch requested: email={}, type={}", email, type);
    }

    private String normalizeEmail(String rawEmail) {
        if (rawEmail == null || rawEmail.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        String email = rawEmail.trim().toLowerCase(Locale.ROOT);
        if (email.length() > 255 || !email.contains("@")) {
            throw new IllegalArgumentException("Email is invalid");
        }
        return email;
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
