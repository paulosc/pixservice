package com.psc.pixservice.infrastructure.persistence.pix;

import com.psc.pixservice.domain.pix.PixStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "pix_transfers",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_pix_end_to_end",
                        columnNames = "end_to_end_id"
                )
        },
        indexes = {
                @Index(name = "idx_pix_from_wallet", columnList = "from_wallet_id"),
                @Index(name = "idx_pix_to_wallet", columnList = "to_wallet_id"),
                @Index(name = "idx_pix_status", columnList = "status")
        }
)
public class PixTransferEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "from_wallet_id", nullable = false)
    private UUID fromWalletId;

    /**
     * Wallet de destino após resolução da PixKey.
     * Pode ser null enquanto a transferência estiver PENDING.
     */
    @Column(name = "to_wallet_id")
    private UUID toWalletId;

    @Column(name = "to_pix_key", nullable = false, length = 140)
    private String toPixKey;

    @Column(name = "end_to_end_id", nullable = false, updatable = false)
    private UUID endToEndId;

    @Column(name = "amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private PixStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /**
     * Controle de concorrência otimista.
     * Essencial para evitar double-confirm em Pix.
     */
    @Version
    @Column(name = "version", nullable = false)
    private long version;

    protected PixTransferEntity() {
        // JPA only
    }

    public PixTransferEntity(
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
        this.id = id;
        this.fromWalletId = fromWalletId;
        this.toWalletId = toWalletId;
        this.toPixKey = toPixKey;
        this.endToEndId = endToEndId;
        this.amount = amount;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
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

    public long getVersion() {
        return version;
    }
}
