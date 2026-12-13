package com.dennis.pesa.features.onboarding.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class AuthResponseDto {
    private String accessToken;
    private String tokenType;
    private String phoneNumber;
    private List<String> paymentChannels;
    private Boolean verified;
}
