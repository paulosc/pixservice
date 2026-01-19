package com.psc.pixservice.application.wallet;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record CreateWalletResult(
        UUID walletId,
        UUID ownerId,
        BigDecimal balance,
        Instant createdAt
) {
}
