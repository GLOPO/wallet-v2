package com.glory.wallet.auth;

import com.glory.wallet.auth.dto.request.RegisterStartRequest;
import com.glory.wallet.auth.dto.request.VerifyOtpRequest;
import com.glory.wallet.auth.dto.response.VerifyOtpResponse;
import com.glory.wallet.common.ApiException;
import com.glory.wallet.integration.sms.SmsSender;
import com.glory.wallet.otp.OtpPurpose;
import com.glory.wallet.otp.OtpService;
import com.glory.wallet.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private static final String REGISTRATION_TOKEN_PREFIX =
            "wallet:registration:token:";

    private static final Duration REGISTRATION_TOKEN_EXPIRY =
            Duration.ofMinutes(10);

    private final UserRepository userRepository;
    private final OtpService otpService;
    private final SmsSender smsSender;
    private final StringRedisTemplate redisTemplate;

    @Override
    public void startRegistration(RegisterStartRequest request) {
        String phone = convertPhone(request.phone());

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

    @Override
    public VerifyOtpResponse verifyRegistrationOtp(VerifyOtpRequest request) {
        String phone = convertPhone(request.phone());

        otpService.verify(phone, OtpPurpose.SIGNUP, request.code());

        String registrationToken = UUID.randomUUID().toString();

        String redisKey = REGISTRATION_TOKEN_PREFIX + registrationToken;

        redisTemplate.opsForValue().set(
                redisKey,
                phone,
                REGISTRATION_TOKEN_EXPIRY
        );

        return new VerifyOtpResponse(registrationToken);
    }

    private String convertPhone(String phone) {
        return "+234" + phone.substring(1);
    }
}
