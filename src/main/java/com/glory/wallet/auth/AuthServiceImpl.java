package com.glory.wallet.auth;

import com.glory.wallet.common.ApiException;
import com.glory.wallet.integration.sms.SmsSender;
import com.glory.wallet.otp.OtpPurpose;
import com.glory.wallet.otp.OtpService;
import com.glory.wallet.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final OtpService otpService;
    private final SmsSender smsSender;

    @Override
    public void startRegistration(RegisterStartRequest request) {
        String phone = "+234" + request.phone().substring(1);

        if(userRepository.existsByPhone(phone)) {
            throw new ApiException(
                    "Phone number is already registered",
                    HttpStatus.CONFLICT,
                    "PHONE_ALREADY_REGISTERED"
            );
        }

        String otp = otpService.generate(phone, OtpPurpose.SIGNUP);
        smsSender.send(phone, "Your verification code is " + otp + ". It expires in 5 minutes.");

    }
}
