package com.psc.pixservice.application.wallet;

import java.time.Instant;
import java.util.UUID;

public record GetWalletBalanceAtQuery(
        UUID walletId,
        Instant at
) {
    public GetWalletBalanceAtQuery {
        if (walletId == null) {
            throw new IllegalArgumentException("walletId is required");
        }
        if (at == null) {
            at = Instant.now();
        }
    }
}
