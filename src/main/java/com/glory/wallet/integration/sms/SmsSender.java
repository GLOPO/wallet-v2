package com.glory.wallet.integration.sms;

public interface SmsSender {
    void send(String phone, String message);
}
