package com.psc.pixservice.application.wallet;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record GetWalletBalanceAtResult(
        UUID walletId,
        BigDecimal balance,
        Instant at
) {
}
