package com.psc.pixservice.infrastructure.persistence.ledger;

import com.psc.pixservice.domain.ledger.LedgerEntryType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "ledger_entries",
        indexes = {
                @Index(name = "idx_ledger_wallet", columnList = "wallet_id"),
                @Index(name = "idx_ledger_reference", columnList = "reference_id"),
                @Index(name = "idx_ledger_occurred_at", columnList = "occurred_at")
        }
)
public class LedgerEntryEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "wallet_id", nullable = false)
    private UUID walletId;

    @Column(name = "reference_id")
    private String referenceId;

    @Column(name = "amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private LedgerEntryType type;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    protected LedgerEntryEntity() {
        // JPA only
    }

    public LedgerEntryEntity(
            UUID id,
            UUID walletId,
            String referenceId,
            BigDecimal amount,
            LedgerEntryType type,
            Instant occurredAt
    ) {
        this.id = id;
        this.walletId = walletId;
        this.referenceId = referenceId;
        this.amount = amount;
        this.type = type;
        this.occurredAt = occurredAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getWalletId() {
        return walletId;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LedgerEntryType getType() {
        return type;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }
}
