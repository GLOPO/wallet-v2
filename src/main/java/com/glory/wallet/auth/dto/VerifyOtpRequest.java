package com.glory.wallet.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record VerifyOtpRequest(
        @NotBlank(message = "Phone Number is required")
        @Pattern(
                regexp = "^0[789][01][0-9]{8}$",
                message = "Enter a valid Nigerian phone number. 08000006300"
        )
        String phone,

        @NotBlank(message = "OTP is required")
        @Pattern(
                regexp = "^[0-9]{6}$",
                message = "OTP must contain exactly 6 digits"
        )
        String code
) {
}
