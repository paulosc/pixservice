package com.psc.pixservice.infrastructure.persistence.idempotency;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "idempotency_keys",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_idempotency_scope_key", columnNames = {"scope", "key"})
        },
        indexes = {
                @Index(name = "idx_idempotency_scope", columnList = "scope"),
                @Index(name = "idx_idempotency_created_at", columnList = "created_at")
        }
)
public class IdempotencyKeyEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "scope", nullable = false, length = 100)
    private String scope;

    @Column(name = "key", nullable = false, length = 255)
    private String key;

    @Column(name = "response", nullable = false, columnDefinition = "text")
    private String response;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected IdempotencyKeyEntity() {
        // JPA only
    }

    public IdempotencyKeyEntity(UUID id, String scope, String key, String response, Instant createdAt) {
        this.id = id;
        this.scope = scope;
        this.key = key;
        this.response = response;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public String getScope() { return scope; }
    public String getKey() { return key; }
    public String getResponse() { return response; }
    public Instant getCreatedAt() { return createdAt; }
}
