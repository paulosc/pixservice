package com.psc.pixservice.application.wallet;

import java.math.BigDecimal;
import java.util.UUID;

public record WithdrawResult(
        UUID walletId,
        BigDecimal currentBalance,
        UUID ledgerEntryId
) {
}
