package com.glory.wallet.otp;

import com.glory.wallet.common.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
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
    private static final String OTP_KEY_PREFIX = "wallet:otp:";
    private static final Duration OTP_COOLDOWN = Duration.ofSeconds(60);

    private final StringRedisTemplate redisTemplate;
    private final PasswordEncoder passwordEncoder;

    private static final int MAX_OTP_ATTEMPT = 3;

    @Override
    public String generate(String phone, OtpPurpose purpose) {
        String otp = String.format(
                Locale.ROOT,
                "%06d",
                SECURE_RANDOM.nextInt(1_000_000)
        );

        String hashedOtp = passwordEncoder.encode(otp);

        String redisKey = buildRedisKey(phone, purpose);

        String coolDownKey = redisKey + ":cooldown";

        Boolean coolDownCreated = redisTemplate.opsForValue()
                        .setIfAbsent(coolDownKey, "1", OTP_COOLDOWN);

        if(!Boolean.TRUE.equals(coolDownCreated)) {
            throw new ApiException(
                    "Please wait 60 seconds before requesting another OTP",
                    HttpStatus.TOO_MANY_REQUESTS,
                    "OTP_RESEND_TOO_SOON"
            );
        }

        redisTemplate.delete(buildAttemptKey(phone, purpose));

        redisTemplate.opsForValue().set(
                redisKey,
                hashedOtp,
                OTP_EXPIRY
        );

        return otp;
    }

    @Override
    public void verify(String phone, OtpPurpose purpose, String code) {
        String redisKey = buildRedisKey(phone, purpose);
        String attemptKey = buildAttemptKey(phone, purpose);

        String storedHash = redisTemplate.opsForValue().get(redisKey);

        if(storedHash == null) {
            throw new ApiException(
                    "OTP has expired or does not exist.",
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "OTP_EXPIRED"
            );
        }

        if(!passwordEncoder.matches(code, storedHash)) {
            Long attempts = redisTemplate.opsForValue().increment(attemptKey);

            if(attempts == null) {
                throw new IllegalStateException(
                        "Could not increment OTP attempt counter"
                );
            }

            if(attempts == 1) {
                redisTemplate.expire(attemptKey, OTP_EXPIRY);
            }

            if (attempts >= MAX_OTP_ATTEMPT) {
                redisTemplate.delete(redisKey);
                redisTemplate.delete(attemptKey);

                throw new ApiException(
                        "Maximum OTP verification attempts exceeded",
                        HttpStatus.TOO_MANY_REQUESTS,
                        "OTP_INVALID"
                );
            }

            throw new ApiException(
                    "Invalid OTP",
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "OTP_INVALID"
            );
        }

        redisTemplate.delete(redisKey);
        redisTemplate.delete(attemptKey);

    }

    private String buildRedisKey (String phone, OtpPurpose purpose) {
        return OTP_KEY_PREFIX
                + purpose.name().toLowerCase(Locale.ROOT)
                + ":"
                + phone;
    }

    private String buildAttemptKey(String phone, OtpPurpose purpose) {
        return buildRedisKey(phone, purpose) + ":attempts";
    }
}
