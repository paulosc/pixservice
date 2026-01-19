package com.psc.pixservice.domain.wallet;

import java.util.Optional;
import java.util.UUID;

public interface WalletRepository {

    /**
     * Busca carteira por ID (sem lock).
     */
    Optional<Wallet> findById(UUID walletId);

    /**
     * Busca carteira por ID aplicando lock pessimista
     * para operações críticas de saldo.
     */
    Optional<Wallet> findByIdForUpdate(UUID walletId);

    /**
     * Persiste o estado atual da carteira.
     */
    void save(Wallet wallet);

    /**
     * Verifica se uma carteira existe pelo ID.
     */
    boolean existsById(UUID walletId);

    /**
     * Verifica se já existe carteira para o owner (user).
     * Usado para garantir 1 carteira por usuário.
     */
    boolean existsByOwnerId(UUID ownerId);

    Optional<Wallet> findByOwnerPixKeyForUpdate(String pixKey);

    boolean existsByOwnerPixKey(String ownerPixKey);

}
