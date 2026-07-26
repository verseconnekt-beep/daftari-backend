package com.dennis.pesa.features.onboarding.service;

import com.dennis.pesa.features.onboarding.dto.*;
import com.dennis.pesa.models.Roles;
import com.dennis.pesa.models.UserEntity;
import com.dennis.pesa.models.Verification;
import com.dennis.pesa.repository.RoleRepository;
import com.dennis.pesa.repository.UserRepository;
import com.dennis.pesa.repository.VerificationRepository;
import com.dennis.pesa.security.JWTGenerator;
import com.dennis.pesa.services.TiaraService;
import lombok.RequiredArgsConstructor;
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
import java.util.UUID;

@Service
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
    private final TiaraService tiaraService;

    @Transactional
    public MessageResponseDto register(RegisterRequestDto dto) {
        String phoneNumber = normalizePhone(dto.getPhoneNumber());
        if (userRepository.existsByPhoneNumber(phoneNumber)) {
            throw new IllegalArgumentException("Phone number is already registered");
        }

        Roles role = roleRepository.findByName("VERIFIED USER")
                .orElseGet(() -> {
                    Roles newRole = new Roles();
                    newRole.setName("VERIFIED USER");
                    return roleRepository.save(newRole);
                });

        UserEntity user = new UserEntity();
        user.setPhoneNumber(phoneNumber);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setVerified(Boolean.FALSE);
        user.setRoles(List.of(role));
        userRepository.save(user);

        createAndSendOtp(phoneNumber, "REGISTER", false);
        return new MessageResponseDto("Registration started. OTP sent to your phone number.");
    }

    @Transactional(readOnly = true)
    public AuthResponseDto login(LoginRequestDto dto) {
        String phoneNumber = normalizePhone(dto.getPhoneNumber());
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(phoneNumber, dto.getPassword())
        );

        UserEntity user = userRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new IllegalArgumentException("Invalid login credentials"));

        if (!Boolean.TRUE.equals(user.getVerified())) {
            throw new IllegalArgumentException("Account is not verified. Verify OTP first.");
        }

        return AuthResponseDto.builder()
                .accessToken(jwtGenerator.generateToken(authentication))
                .tokenType("Bearer")
                .phoneNumber(user.getPhoneNumber())
                .verified(user.getVerified())
                .build();
    }

    @Transactional
    public MessageResponseDto forgotPassword(ForgotPasswordRequestDto dto) {
        String phoneNumber = normalizePhone(dto.getPhoneNumber());
        userRepository.findByPhoneNumber(phoneNumber).ifPresent(u -> createAndSendOtp(phoneNumber, "FORGOT_PASSWORD", true));
        return new MessageResponseDto("If the phone number exists, a password reset OTP has been sent.");
    }

    @Transactional
    public MessageResponseDto resendOtp(ResendOtpRequestDto dto) {
        String phoneNumber = normalizePhone(dto.getPhoneNumber());
        String type = dto.getType();

        Verification existing = verificationRepository.findTopByPhoneNumberAndTypeOrderByCreatedAtDesc(phoneNumber, type)
                .orElseThrow(() -> new IllegalArgumentException("No pending OTP found for this phone number and type"));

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
            verificationRepository.deleteByPhoneNumberAndType(phoneNumber, "REGISTER");

            Authentication authentication = new UsernamePasswordAuthenticationToken(
                    phoneNumber,
                    null,
                    user.getRoles().stream().map(r -> new SimpleGrantedAuthority(r.getName())).toList()
            );

            return VerifyOtpResponseDto.builder()
                    .nextStep("AUTHENTICATED")
                    .message("Phone number verified successfully")
                    .accessToken(jwtGenerator.generateToken(authentication))
                    .tokenType("Bearer")
                    .build();
        }

        String resetToken = UUID.randomUUID().toString();
        verification.setActionToken(resetToken);
        verification.setOtp("000000");
        verification.setExpiresAt(Instant.now().plus(RESET_TOKEN_EXPIRY_MINUTES, ChronoUnit.MINUTES));
        verificationRepository.save(verification);

        return VerifyOtpResponseDto.builder()
                .nextStep("RESET_PASSWORD")
                .message("OTP verified. Use reset token to set new password.")
                .resetToken(resetToken)
                .build();
    }

    @Transactional
    public MessageResponseDto resetPassword(ResetPasswordRequestDto dto) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }

        Verification verification = verificationRepository
                .findByActionTokenAndExpiresAtAfter(dto.getResetToken(), Instant.now())
                .filter(v -> "FORGOT_PASSWORD".equals(v.getType()))
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired reset token"));

        UserEntity user = userRepository.findByPhoneNumber(verification.getPhoneNumber())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        userRepository.save(user);
        verificationRepository.deleteByPhoneNumberAndType(verification.getPhoneNumber(), "FORGOT_PASSWORD");

        return new MessageResponseDto("Password reset successfully");
    }

    private void createAndSendOtp(String phoneNumber, String type, boolean forgotPassword) {
        verificationRepository.deleteByPhoneNumberAndType(phoneNumber, type);

        String otp = generateOtp();
        Verification verification = new Verification();
        verification.setPhoneNumber(phoneNumber);
        verification.setType(type);
        verification.setOtp(otp);
        verification.setExpiresAt(Instant.now().plus(OTP_EXPIRY_MINUTES, ChronoUnit.MINUTES));
        verificationRepository.save(verification);

        if (forgotPassword) {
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
            throw new IllegalArgumentException("Phone number must contain 9 to 15 digits");
        }
        return digits;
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
