package com.psc.pixservice.domain.ledger;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface LedgerRepository {

    /**
     * Persiste uma entrada de ledger (append-only).
     */
    void save(LedgerEntry entry);

    /**
     * Retorna todas as entradas do ledger de uma carteira.
     * Usado principalmente para auditoria.
     */
    List<LedgerEntry> findByWalletId(UUID walletId);

    /**
     * Calcula o saldo da carteira até um determinado instante.
     * Essencial para saldo histórico.
     */
    BigDecimal calculateBalanceAt(UUID walletId, Instant at);

    List<LedgerEntry> findByWalletIdUntil(
            UUID walletId,
            Instant until
    );
}
