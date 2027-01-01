package com.glory.wallet.auth.service;

import com.glory.wallet.auth.dto.request.RegisterCompleteRequest;
import com.glory.wallet.auth.dto.request.RegisterStartRequest;
import com.glory.wallet.auth.dto.request.VerifyOtpRequest;
import com.glory.wallet.auth.dto.response.RegisterCompleteResponse;
import com.glory.wallet.auth.dto.response.VerifyOtpResponse;

public interface AuthService {

    void startRegistration(RegisterStartRequest request);

    VerifyOtpResponse verifyRegistrationOtp(VerifyOtpRequest request);

    RegisterCompleteResponse completeRegistration(RegisterCompleteRequest request);
}
