package com.glory.wallet.auth;

import com.glory.wallet.auth.dto.request.LoginRequest;
import com.glory.wallet.auth.dto.request.RegisterCompleteRequest;
import com.glory.wallet.auth.dto.request.RegisterStartRequest;
import com.glory.wallet.auth.dto.request.VerifyOtpRequest;
import com.glory.wallet.auth.dto.response.LoginResponse;
import com.glory.wallet.auth.dto.response.RegisterCompleteResponse;
import com.glory.wallet.auth.dto.response.VerifyOtpResponse;
import com.glory.wallet.auth.service.AuthService;
import com.glory.wallet.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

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

    @PostMapping("/register/complete")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<RegisterCompleteResponse> completeRegistration(
            @Valid @RequestBody RegisterCompleteRequest request) {

        RegisterCompleteResponse response = authService.completeRegistration(request);

        return ApiResponse.ok(
                "Registration completed successfullt",
                response
        );
    }

    @PostMapping("/otp/resend")
    public ApiResponse<Void> resendOtp(
            @Valid @RequestBody RegisterStartRequest request) {
        authService.startRegistration(request);

        return ApiResponse.ok(
                "OTP has been resent",
                null
        );
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(
                "Login successful",
                authService.login(request)
        );
    }
}
