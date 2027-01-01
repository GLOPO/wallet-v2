package com.glory.wallet.auth.service.impl;

import com.glory.wallet.account.Wallet;
import com.glory.wallet.account.WalletRepository;
import com.glory.wallet.account.enums.WalletStatus;
import com.glory.wallet.account.enums.WalletType;
import com.glory.wallet.auth.RegisterMapper;
import com.glory.wallet.auth.dto.request.LoginRequest;
import com.glory.wallet.auth.dto.request.RegisterCompleteRequest;
import com.glory.wallet.auth.dto.request.RegisterStartRequest;
import com.glory.wallet.auth.dto.request.VerifyOtpRequest;
import com.glory.wallet.auth.dto.response.LoginResponse;
import com.glory.wallet.auth.dto.response.RegisterCompleteResponse;
import com.glory.wallet.auth.dto.response.VerifyOtpResponse;
import com.glory.wallet.auth.service.AuthService;
import com.glory.wallet.auth.service.TokenService;
import com.glory.wallet.common.ApiException;
import com.glory.wallet.integration.identity.IdentityVerifier;
import com.glory.wallet.integration.sms.SmsSender;
import com.glory.wallet.otp.OtpPurpose;
import com.glory.wallet.otp.OtpService;
import com.glory.wallet.user.Role;
import com.glory.wallet.user.User;
import com.glory.wallet.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    private final IdentityVerifier identityVerifier;
    private final PasswordEncoder passwordEncoder;
    private final WalletRepository walletRepository;
    private final RegisterMapper registerMapper;
    private final TokenService tokenService;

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

    @Override
    @Transactional
    public RegisterCompleteResponse completeRegistration(RegisterCompleteRequest request) {
        String redisKey = REGISTRATION_TOKEN_PREFIX + request.registrationToken();

        String phone = redisTemplate.opsForValue().get(redisKey);

        if(phone == null) {
            throw new ApiException(
                    "Invalid or Expired registration token",
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "REGISTRATION_TOKEN_INVALID"
            );
        }

        if(userRepository.existsByPhone(phone)) {
            throw new ApiException(
                    "Phone number is already registered",
                    HttpStatus.CONFLICT,
                    "PHONE_ALREADY_REGISTERED"
            );
        }

        if(!identityVerifier.verify(request.idType(), request.idNumber())) {
            throw new ApiException(
                    "Identity verification failed",
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "IDENTITY_VERIFICATION_FAILED"
            );
        }

        User user = User.builder()
                .fullName(request.fullName())
                .phone(phone)
                .role(Role.USER)
                .passwordHash(passwordEncoder.encode(request.password()))
                .build();
        User savedUser = userRepository.save(user);

        String account = phone.substring(4);

        Wallet wallet = Wallet.builder()
                .user(savedUser)
                .type(WalletType.USER)
                .status(WalletStatus.ACTIVE)
                .accountNumber(account)
                .build();
        Wallet savedWallet = walletRepository.save(wallet);

        RegisterCompleteResponse response = registerMapper.toRegisterCompleteResponse(savedUser, savedWallet);

        redisTemplate.delete(redisKey);

        return response;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        String phone = convertPhone(request.phone());

        User user = userRepository.findByPhone(phone)
                .orElseThrow(this::invalidCredentials);

        String passwordHash = user.getPasswordHash();

        if(!passwordEncoder.matches(request.password(), passwordHash)) {
            throw invalidCredentials();
        }

        return new LoginResponse(tokenService.createAccessToken(user));
    }

    private String convertPhone(String phone) {
        return "+234" + phone.substring(1);
    }

    private ApiException invalidCredentials() {
        throw new ApiException(
                "Invalid phone number or password",
                HttpStatus.UNAUTHORIZED,
                "INVALID_CREDENTIALS"
        );
    }
}
