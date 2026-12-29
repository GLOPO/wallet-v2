package com.glory.wallet.otp;

public interface OtpService {
    String generate(String phone, OtpPurpose purpose);
}
