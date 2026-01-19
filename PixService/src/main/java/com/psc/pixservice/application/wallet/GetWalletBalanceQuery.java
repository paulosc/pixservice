package com.psc.pixservice.application.wallet;

import java.util.UUID;

public record GetWalletBalanceQuery(
        UUID walletId
) {
    public GetWalletBalanceQuery {
        if (walletId == null) {
            throw new IllegalArgumentException("walletId is required");
        }
    }
}
