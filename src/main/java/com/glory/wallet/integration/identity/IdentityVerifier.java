package com.glory.wallet.integration.identity;

import com.glory.wallet.auth.IdType;

public interface IdentityVerifier {

    boolean verify (IdType idType, String idNumber);
}
