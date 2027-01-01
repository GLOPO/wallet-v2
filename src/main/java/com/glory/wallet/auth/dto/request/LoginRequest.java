package com.glory.wallet.auth.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record LoginRequest(
        @NotBlank(message = "Phone Number is required")
        @Pattern(
                regexp = "^0[789][01][0-9]{8}$",
                message = "Enter a valid Nigerian phone number. 08000006300"
        )
        String phone,

        @NotBlank(message = "Password is required")
        String password
) {
}
