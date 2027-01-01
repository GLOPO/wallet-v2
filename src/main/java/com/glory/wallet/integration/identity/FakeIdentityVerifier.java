package com.glory.wallet.integration.identity;

import com.glory.wallet.auth.IdType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile("dev")
public class FakeIdentityVerifier implements IdentityVerifier {
    @Override
    public boolean verify(IdType idType, String idNumber) {
        return !idNumber.endsWith("0000");
    }
}
