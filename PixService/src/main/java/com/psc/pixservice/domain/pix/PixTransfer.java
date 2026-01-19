package com.psc.pixservice.domain.pix;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class PixTransfer {

    private final UUID id;
    private final UUID fromWalletId;
    private UUID toWalletId;
    private final String toPixKey;
    private final UUID endToEndId;
    private final BigDecimal amount;
    private PixStatus status;
    private final Instant createdAt;
    private Instant updatedAt;

    private PixTransfer(
            UUID id,
            UUID fromWalletId,
            UUID toWalletId,
            String toPixKey,
            UUID endToEndId,
            BigDecimal amount,
            PixStatus status,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = Objects.requireNonNull(id, "id is required");
        this.fromWalletId = Objects.requireNonNull(fromWalletId, "fromWalletId is required");
        this.toWalletId = toWalletId; // pode ser null
        this.toPixKey = Objects.requireNonNull(toPixKey, "toPixKey is required");
        this.endToEndId = Objects.requireNonNull(endToEndId, "endToEndId is required");
        this.amount = Objects.requireNonNull(amount, "amount is required");
        this.status = Objects.requireNonNull(status, "status is required");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt is required");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt is required");
    }

    /* ========= Factory: criação ========= */

    public static PixTransfer create(
            UUID fromWalletId,
            BigDecimal amount,
            String toPixKey,
            Instant now
    ) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (toPixKey == null || toPixKey.isBlank()) {
            throw new IllegalArgumentException("Pix key is required");
        }

        return new PixTransfer(
                UUID.randomUUID(),
                fromWalletId,
                null,
                toPixKey,
                UUID.randomUUID(),
                amount,
                PixStatus.PENDING,
                now,
                now
        );
    }

    /* ========= Factory: reidratação ========= */

    public static PixTransfer restore(
            UUID id,
            UUID fromWalletId,
            UUID toWalletId,
            String toPixKey,
            UUID endToEndId,
            BigDecimal amount,
            PixStatus status,
            Instant createdAt,
            Instant updatedAt
    ) {
        return new PixTransfer(
                id,
                fromWalletId,
                toWalletId,
                toPixKey,
                endToEndId,
                amount,
                status,
                createdAt,
                updatedAt
        );
    }

    /* ========= Comportamentos de domínio ========= */

    public void defineToWallet(UUID toWalletId) {
        if (this.toWalletId != null) {
            throw new IllegalStateException("toWalletId already defined");
        }
        this.toWalletId = Objects.requireNonNull(toWalletId, "toWalletId is required");
    }

    public void confirm(Instant occurredAt) {
        if (status == PixStatus.CONFIRMED) return;
        if (status == PixStatus.REJECTED) {
            throw new IllegalStateException("Cannot CONFIRM a REJECTED transfer");
        }
        this.status = PixStatus.CONFIRMED;
        this.updatedAt = occurredAt;
    }

    public void reject(Instant occurredAt) {
        if (status == PixStatus.REJECTED) return;
        if (status == PixStatus.CONFIRMED) {
            throw new IllegalStateException("Cannot REJECT a CONFIRMED transfer");
        }
        this.status = PixStatus.REJECTED;
        this.updatedAt = occurredAt;
    }

    public void assignToWallet(UUID toWalletId) {
        if (this.toWalletId != null) {
            return; // já associado, idempotente
        }
        if (toWalletId == null) {
            throw new IllegalArgumentException("toWalletId cannot be null");
        }
        this.toWalletId = toWalletId;
    }

    /* ========= Getters ========= */

    public UUID getId() {
        return id;
    }

    public UUID getFromWalletId() {
        return fromWalletId;
    }

    public UUID getToWalletId() {
        return toWalletId;
    }

    public String getToPixKey() {
        return toPixKey;
    }

    public UUID getEndToEndId() {
        return endToEndId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public PixStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
