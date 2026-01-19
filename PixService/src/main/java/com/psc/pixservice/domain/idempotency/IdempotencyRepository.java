package com.psc.pixservice.domain.idempotency;

import java.util.Optional;

public interface IdempotencyRepository {

    Optional<IdempotencyKey> find(String scope, String key);

    void save(IdempotencyKey idempotencyKey);
}
