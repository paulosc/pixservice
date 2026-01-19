package com.psc.pixservice.domain.ledger;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class LedgerEntry {

    private final UUID walletId;
    private final BigDecimal amount;
    private final LedgerEntryType type;
    private final String referenceId;
    private final Instant occurredAt;

    public LedgerEntry(
            UUID walletId,
            BigDecimal amount,
            LedgerEntryType type,
            String referenceId,
            Instant occurredAt
    ) {
        this.walletId = Objects.requireNonNull(walletId);
        this.amount = Objects.requireNonNull(amount);
        this.type = Objects.requireNonNull(type);
        this.referenceId = referenceId;
        this.occurredAt = Objects.requireNonNull(occurredAt);

        validate();
    }

    private void validate() {
        if (amount.compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException("Ledger entry amount cannot be zero");
        }
    }

    public UUID getWalletId() {
        return walletId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LedgerEntryType getType() {
        return type;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

}
