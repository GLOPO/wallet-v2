package com.glory.wallet.auth;

import com.glory.wallet.auth.dto.request.RegisterStartRequest;
import com.glory.wallet.auth.service.impl.AuthServiceImpl;
import com.glory.wallet.common.ApiException;
import com.glory.wallet.integration.sms.SmsSender;
import com.glory.wallet.otp.OtpService;
import com.glory.wallet.user.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private OtpService otpService;

    @Mock
    private SmsSender smsSender;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void startRegistration_shouldThrowException_whenPhoneAlreadyRegistered() {

        // Arrange
        RegisterStartRequest request =
                new RegisterStartRequest("08031234567");

        String normalizedPhone = "+2348031234567";

        when(userRepository.existsByPhone(normalizedPhone))
                .thenReturn(true);

        // Act
        ApiException exception = assertThrows(
                ApiException.class,
                () -> authService.startRegistration(request)
        );

        // Assert exception details
        assertEquals(
                HttpStatus.CONFLICT,
                exception.getHttpStatus()
        );

        assertEquals(
                "PHONE_ALREADY_REGISTERED",
                exception.getErrorCode()
        );

        // Verify OTP was never generated
        verify(otpService, never())
                .generate(anyString(), any());

        // Verify SMS was never sent
        verify(smsSender, never())
                .send(anyString(), anyString());

        // Verify the normalized phone was checked
        verify(userRepository).existsByPhone(normalizedPhone);
    }
}
