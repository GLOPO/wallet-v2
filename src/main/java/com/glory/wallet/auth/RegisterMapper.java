package com.glory.wallet.auth;

import com.glory.wallet.account.Wallet;
import com.glory.wallet.auth.dto.response.RegisterCompleteResponse;
import com.glory.wallet.user.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RegisterMapper {

    RegisterCompleteResponse toRegisterCompleteResponse(
            User user,
            Wallet wallet
    );
}
