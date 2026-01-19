package com.psc.pixservice.infrastructure.persistence.idempotency;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SpringDataIdempotencyRepository extends JpaRepository<IdempotencyKeyEntity, UUID> {

    Optional<IdempotencyKeyEntity> findByScopeAndKey(String scope, String key);

    /**
     * Opcional: lock pessimista, se você quiser garantir exclusão mútua
     * em casos raros de corrida por scope+key.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from IdempotencyKeyEntity i where i.scope = :scope and i.key = :key")
    Optional<IdempotencyKeyEntity> findByScopeAndKeyForUpdate(
            @Param("scope") String scope,
            @Param("key") String key
    );
}
