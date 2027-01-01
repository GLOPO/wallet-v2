package com.glory.wallet.auth.dto.response;

public record RegisterCompleteResponse(
        String fullName,
        String phone,
        String accountNumber,
        short tier
) {
}
