package com.glory.wallet.auth;

import com.glory.wallet.auth.dto.request.RegisterStartRequest;
import com.glory.wallet.auth.dto.request.VerifyOtpRequest;
import com.glory.wallet.auth.dto.response.VerifyOtpResponse;
import com.glory.wallet.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register/start")
    public ApiResponse<Void> startRegistration(
            @Valid @RequestBody RegisterStartRequest request) {
        authService.startRegistration(request);

        return ApiResponse.ok(
                "Registration OTP sent successfully",
                null
        );
    }

    @PostMapping("/register/verify-otp")
    public ApiResponse<VerifyOtpResponse> verifyOtp(
            @Valid @RequestBody VerifyOtpRequest request
            ) {
        VerifyOtpResponse response = authService.verifyRegistrationOtp(request);

        return ApiResponse.ok(
            "Phone number verified successfully",
                response
        );
    }
}
