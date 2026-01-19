package com.psc.pixservice.domain.pix;

import java.util.Optional;
import java.util.UUID;

public interface PixTransferRepository {

    /**
     * Persiste ou atualiza uma transferência Pix.
     */
    void save(PixTransfer transfer);

    /**
     * Busca por endToEndId (sem lock).
     * Usado para consultas e validações simples.
     */
    Optional<PixTransfer> findByEndToEndId(UUID endToEndId);

    /**
     * Busca por endToEndId com lock pessimista.
     * Usado em processamento de webhook / eventos Pix.
     */
    Optional<PixTransfer> findByEndToEndIdForUpdate(UUID endToEndId);

    /**
     * Verifica existência para garantir idempotência
     * na criação de transferências.
     */
    boolean existsByEndToEndId(UUID endToEndId);
}
