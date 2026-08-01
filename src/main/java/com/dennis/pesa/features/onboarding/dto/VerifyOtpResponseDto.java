package com.dennis.pesa.features.onboarding.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VerifyOtpResponseDto {
    private String nextStep;
    private String message;
    private String registrationToken;
    private String resetToken;
    private String accessToken;
    private String tokenType;
}
