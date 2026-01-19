package com.psc.pixservice.infrastructure.repository;

import com.psc.pixservice.domain.idempotency.IdempotencyKey;
import com.psc.pixservice.domain.idempotency.IdempotencyRepository;
import com.psc.pixservice.infrastructure.persistence.idempotency.IdempotencyKeyEntity;
import com.psc.pixservice.infrastructure.persistence.idempotency.SpringDataIdempotencyRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public class IdempotencyRepositoryImpl implements IdempotencyRepository {

    private final SpringDataIdempotencyRepository repository;

    public IdempotencyRepositoryImpl(SpringDataIdempotencyRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<IdempotencyKey> find(String scope, String key) {
        return repository.findByScopeAndKey(scope, key)
                .map(this::toDomain);
    }

    @Override
    public void save(IdempotencyKey idempotencyKey) {
        try {
            repository.save(toEntity(idempotencyKey));
        } catch (DataIntegrityViolationException e) {
            // Corrida: outro request gravou o mesmo (scope,key) primeiro.
            // Idempotência: não é erro de negócio; o caller deve consultar via find().
            // Aqui a gente pode simplesmente "ignorar" ou relançar uma exception de concorrência.
        }
    }

    private IdempotencyKeyEntity toEntity(IdempotencyKey key) {
        return new IdempotencyKeyEntity(
                UUID.randomUUID(),
                key.scope(),
                key.key(),
                key.response(),
                key.createdAt() == null ? Instant.now() : key.createdAt()
        );
    }

    private IdempotencyKey toDomain(IdempotencyKeyEntity entity) {
        return new IdempotencyKey(
                entity.getScope(),
                entity.getKey(),
                entity.getResponse(),
                entity.getCreatedAt()
        );
    }
}
