package com.psc.pixservice.application.wallet;

import java.math.BigDecimal;
import java.util.UUID;

public record DepositResult(
        UUID walletId,
        BigDecimal currentBalance,
        UUID ledgerEntryId
) {
}
