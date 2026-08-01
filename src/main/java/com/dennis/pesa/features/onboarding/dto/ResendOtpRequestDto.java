package com.dennis.pesa.features.onboarding.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class ResendOtpRequestDto {
    @NotBlank(message = "Email is required")
    @Email(message = "Email is invalid")
    private String email;

    @NotBlank(message = "Type is required")
    @Pattern(regexp = "^(REGISTER|FORGOT_PASSWORD)$", message = "Type must be REGISTER or FORGOT_PASSWORD")
    private String type;
}
