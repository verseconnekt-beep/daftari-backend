package com.dennis.pesa.features.onboarding.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class VerifyOtpRequestDto {
    @NotBlank(message = "Email is required")
    @Email(message = "Email is invalid")
    private String email;

    @NotBlank(message = "OTP is required")
    @Pattern(regexp = "^[0-9]{6}$", message = "OTP must be 6 digits")
    private String otp;

    @NotBlank(message = "Type is required")
    @Pattern(regexp = "^(REGISTER|FORGOT_PASSWORD)$", message = "Type must be REGISTER or FORGOT_PASSWORD")
    private String type;
}
