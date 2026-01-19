package com.psc.pixservice.application.wallet;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record WithdrawCommand(
        UUID walletId,
        BigDecimal amount,
        Instant occurredAt
) {
    public WithdrawCommand {
        if (walletId == null) {
            throw new IllegalArgumentException("walletId is required");
        }
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        if (occurredAt == null) {
            occurredAt = Instant.now();
        }
    }
}
