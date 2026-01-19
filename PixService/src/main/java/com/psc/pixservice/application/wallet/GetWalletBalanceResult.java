package com.psc.pixservice.application.wallet;

import java.math.BigDecimal;
import java.util.UUID;

public record GetWalletBalanceResult(
        UUID walletId,
        BigDecimal balance
) {
}
