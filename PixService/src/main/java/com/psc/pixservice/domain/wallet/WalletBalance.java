package com.psc.pixservice.domain.wallet;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record WalletBalance(
        UUID walletId,
        BigDecimal balance,
        Instant at
) {

    public WalletBalance {
        if (walletId == null) {
            throw new IllegalArgumentException("walletId is required");
        }
        if (balance == null) {
            throw new IllegalArgumentException("balance is required");
        }
        if (at == null) {
            throw new IllegalArgumentException("timestamp is required");
        }
    }

    public static WalletBalance current(UUID walletId, BigDecimal balance) {
        return new WalletBalance(walletId, balance, Instant.now());
    }
}
