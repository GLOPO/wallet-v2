package com.glory.wallet.auth;

import com.glory.wallet.common.ApiException;
import com.glory.wallet.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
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

    }
}
