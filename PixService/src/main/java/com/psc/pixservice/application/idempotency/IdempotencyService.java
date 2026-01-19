package com.psc.pixservice.application.idempotency;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.psc.pixservice.domain.idempotency.IdempotencyKey;
import com.psc.pixservice.domain.idempotency.IdempotencyRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.function.Supplier;

@Service
public class IdempotencyService {

    private final IdempotencyRepository repository;
    private final ObjectMapper objectMapper;

    public IdempotencyService(
            IdempotencyRepository repository,
            ObjectMapper objectMapper
    ) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    /**
     * Executa uma operação de forma idempotente.
     *
     * - Primeira execução: executa o supplier, persiste o resultado e retorna.
     * - Execuções subsequentes (mesma scope + key): retorna o resultado original.
     * - Concorrência: segura via constraint única e retry controlado.
     */
    public <T> T execute(
            String scope,
            String key,
            Class<T> responseType,
            Supplier<T> operation
    ) {

        Optional<IdempotencyKey> existing = repository.find(scope, key);
        if (existing.isPresent()) {
            return deserialize(existing.get().response(), responseType);
        }

        T result = operation.get();
        String serializedResult = serialize(result);

        try {
            repository.save(new IdempotencyKey(
                    scope,
                    key,
                    serializedResult,
                    Instant.now()
            ));
        } catch (DataIntegrityViolationException ex) {
            // Race condition: outra thread/processo gravou antes
            IdempotencyKey persisted = repository.find(scope, key)
                    .orElseThrow(() ->
                            new IllegalStateException("Idempotency key exists but cannot be retrieved"));
            return deserialize(persisted.response(), responseType);
        }

        return result;
    }

    private String serialize(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize idempotent response", e);
        }
    }

    private <T> T deserialize(String json, Class<T> type) {
        try {
            return objectMapper.readValue(json, type);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to deserialize idempotent response", e);
        }
    }
}
