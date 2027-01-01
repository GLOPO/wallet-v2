package com.glory.wallet.auth;

import com.glory.wallet.auth.dto.request.RegisterStartRequest;
import com.glory.wallet.auth.dto.request.VerifyOtpRequest;
import com.glory.wallet.auth.dto.response.VerifyOtpResponse;

public interface AuthService {

    void startRegistration(RegisterStartRequest request);

    VerifyOtpResponse verifyRegistrationOtp(VerifyOtpRequest request);
}
