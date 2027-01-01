package com.glory.wallet.auth.dto.request;

import com.glory.wallet.auth.IdType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterCompleteRequest(
        @NotBlank(message = "Registration token must be present")
        String registrationToken,

        @NotBlank(message = "Full name is required")
        @Size(max = 250, message = "Full name cannot exceed 250 characters")
        String fullName,

        @NotBlank(message = "Password is required")
        @Size(
                min = 8,
                max = 64,
                message = "Password must be between 8 and 64 characters"
        )
        String password,

        @NotNull(message = "IdType is required")
        IdType idType,

        @NotBlank(message = "ID number is required")
        @Pattern(
                regexp = "^[0-9]{11}$",
                message = "ID number must contain exactly 11 digits"
        )
        String idNumber
) {
}
