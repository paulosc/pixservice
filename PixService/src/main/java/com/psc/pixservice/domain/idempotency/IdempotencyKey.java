package com.psc.pixservice.domain.idempotency;

import java.time.Instant;
import java.util.Objects;

public record IdempotencyKey(
        String scope,
        String key,
        String response,
        Instant createdAt
) {

    public IdempotencyKey {
        Objects.requireNonNull(scope, "scope must not be null");
        Objects.requireNonNull(key, "key must not be null");
        Objects.requireNonNull(response, "response must not be null");
        Objects.requireNonNull(createdAt, "createdAt must not be null");

        if (scope.isBlank()) {
            throw new IllegalArgumentException("scope must not be blank");
        }

        if (key.isBlank()) {
            throw new IllegalArgumentException("key must not be blank");
        }
    }
}
