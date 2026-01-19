package com.psc.pixservice.domain.wallet;

import java.math.BigDecimal;
import java.util.UUID;

public class InsufficientBalanceException extends RuntimeException {

    private final UUID walletId;
    private final BigDecimal currentBalance;
    private final BigDecimal attemptedAmount;

    public InsufficientBalanceException(
            UUID walletId,
            BigDecimal currentBalance,
            BigDecimal attemptedAmount
    ) {
        super(String.format(
                "Insufficient balance for wallet %s. Balance: %s, Attempted: %s",
                walletId, currentBalance, attemptedAmount
        ));
        this.walletId = walletId;
        this.currentBalance = currentBalance;
        this.attemptedAmount = attemptedAmount;
    }

    public UUID getWalletId() {
        return walletId;
    }

    public BigDecimal getCurrentBalance() {
        return currentBalance;
    }

    public BigDecimal getAttemptedAmount() {
        return attemptedAmount;
    }
}
