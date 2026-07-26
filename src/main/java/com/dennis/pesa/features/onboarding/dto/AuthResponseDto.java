package com.dennis.pesa.features.onboarding.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthResponseDto {
    private String accessToken;
    private String tokenType;
    private String phoneNumber;
    private Boolean verified;
}
