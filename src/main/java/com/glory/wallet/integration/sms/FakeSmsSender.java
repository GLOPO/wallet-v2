package com.glory.wallet.integration.sms;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@Component
@Profile("dev")
public class FakeSmsSender implements SmsSender {
    @Override
    public void send(String phone, String message) {

        log.info(message);
    }
}
