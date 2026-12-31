package com.glory.wallet.auth;

import com.glory.wallet.auth.dto.RegisterStartRequest;
import com.glory.wallet.auth.dto.VerifyOtpRequest;
import com.glory.wallet.auth.dto.VerifyOtpResponse;

public interface AuthService {

    void startRegistration(RegisterStartRequest request);

    VerifyOtpResponse verifyRegistrationOtp(VerifyOtpRequest request);
}
