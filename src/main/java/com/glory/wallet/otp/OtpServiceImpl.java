package com.glory.wallet.otp;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class OtpServiceImpl implements OtpService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final Duration OTP_EXPIRY = Duration.ofMinutes(5);
    private static final String OTP_KEY_PREFIX = "wallet:otp";

    private final StringRedisTemplate redisTemplate;
    private final PasswordEncoder passwordEncoder;

    @Override
    public String generate(String phone, OtpPurpose purpose) {
        String otp = String.format(
                Locale.ROOT,
                "%06d",
                SECURE_RANDOM.nextInt(1_000_000)
        );

        String hashedOtp = passwordEncoder.encode(otp);

        String redisKey = OTP_KEY_PREFIX
                + purpose.name().toLowerCase(Locale.ROOT)
                + ":"
                + phone;

        redisTemplate.opsForValue().set(
                redisKey,
                hashedOtp,
                OTP_EXPIRY
        );

        return otp;
    }
}
