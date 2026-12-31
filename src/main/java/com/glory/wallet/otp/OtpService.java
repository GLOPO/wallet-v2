package com.glory.wallet.otp;

public interface OtpService {
    String generate(String phone, OtpPurpose purpose);

    void verify(String phone, OtpPurpose purpose, String code);
}
