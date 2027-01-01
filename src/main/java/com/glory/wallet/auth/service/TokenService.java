package com.glory.wallet.auth.service;

import com.glory.wallet.user.User;

public interface TokenService {
    String createAccessToken(User user);
}
