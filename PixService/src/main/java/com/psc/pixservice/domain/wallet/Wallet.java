package com.psc.pixservice.domain.wallet;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class Wallet {

    private final UUID id;
    private final UUID ownerId;
    private final String ownerPixKey;

    private BigDecimal balance;
    private final Instant createdAt;

    private Wallet(
            UUID id,
            UUID ownerId,
            String ownerPixKey,
            BigDecimal balance,
            Instant createdAt
    ) {
        this.id = id;
        this.ownerId = ownerId;
        this.ownerPixKey = ownerPixKey;
        this.balance = balance;
        this.createdAt = createdAt;
    }

    /* ========= Factory ========= */

    public static Wallet create(
            UUID id,
            UUID ownerId,
            String ownerPixKey,
            Instant createdAt
    ) {
        if (id == null) {
            throw new IllegalArgumentException("id is required");
        }
        if (ownerId == null) {
            throw new IllegalArgumentException("ownerId is required");
        }

        if (ownerPixKey == null || ownerPixKey.isBlank()) throw new IllegalArgumentException("ownerPixKey is required");

        return new Wallet(
                id,
                ownerId,
                ownerPixKey,
                BigDecimal.ZERO,
                createdAt == null ? Instant.now() : createdAt
        );
    }

    /**
     * Reidrata a Wallet a partir do estado persistido.
     * NÃO executa regras de negócio.
     */
    public static Wallet restore(
            UUID id,
            UUID ownerId,
            String ownerPixKey,
            BigDecimal balance,
            Instant createdAt
    ) {
        return new Wallet(
                id,
                ownerId,
                ownerPixKey,
                balance,
                createdAt
        );
    }

    public void withdraw(BigDecimal amount) {
        validateWithdraw(amount);
        this.balance = this.balance.subtract(amount);
    }

    private void validateWithdraw(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdraw amount must be positive");
        }
        if (balance.compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient balance");
        }
    }

    /* ========= Domain Behavior ========= */

    public void credit(BigDecimal amount) {
        validateAmount(amount);
        this.balance = this.balance.add(amount);
    }

    public void debit(BigDecimal amount) {
        validateAmount(amount);

        if (this.balance.compareTo(amount) < 0) {
            throw new InsufficientBalanceException(
                    this.id,
                    this.balance,
                    amount
            );
        }

        this.balance = this.balance.subtract(amount);
    }

    public boolean hasSufficientBalance(BigDecimal amount) {
        validateAmount(amount);
        return this.balance.compareTo(amount) >= 0;
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }

    /* ========= Getters ========= */

    public UUID getId() {
        return id;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getOwnerPixKey() {
        return ownerPixKey;
    }
}
