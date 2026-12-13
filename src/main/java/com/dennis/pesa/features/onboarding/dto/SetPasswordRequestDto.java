package com.dennis.pesa.features.onboarding.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class SetPasswordRequestDto {
    @NotBlank(message = "Registration token is required")
    private String registrationToken;

    @NotBlank(message = "PIN is required")
    @Pattern(regexp = "^[0-9]{4}$", message = "PIN must be 4 digits")
    private String pin;

    @NotBlank(message = "Confirm PIN is required")
    @Pattern(regexp = "^[0-9]{4}$", message = "Confirm PIN must be 4 digits")
    private String confirmPin;
}
