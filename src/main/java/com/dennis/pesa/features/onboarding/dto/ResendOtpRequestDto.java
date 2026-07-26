package com.dennis.pesa.features.onboarding.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class ResendOtpRequestDto {
    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^\\+?[0-9]{9,15}$", message = "Phone number must contain 9 to 15 digits")
    private String phoneNumber;

    @NotBlank(message = "Type is required")
    @Pattern(regexp = "^(REGISTER|FORGOT_PASSWORD)$", message = "Type must be REGISTER or FORGOT_PASSWORD")
    private String type;
}
