package com.psc.pixservice.infrastructure.repository;

import com.psc.pixservice.domain.ledger.LedgerEntry;
import com.psc.pixservice.domain.ledger.LedgerRepository;
import com.psc.pixservice.infrastructure.persistence.ledger.LedgerEntryEntity;
import com.psc.pixservice.infrastructure.persistence.ledger.SpringDataLedgerRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public class LedgerRepositoryImpl implements LedgerRepository {

    private final SpringDataLedgerRepository repository;

    public LedgerRepositoryImpl(SpringDataLedgerRepository repository) {
        this.repository = repository;
    }

    @Override
    public void save(LedgerEntry entry) {
        repository.save(toEntity(entry));
    }

    @Override
    public List<LedgerEntry> findByWalletId(UUID walletId) {
        return repository.findByWalletId(walletId)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public BigDecimal calculateBalanceAt(UUID walletId, Instant at) {
        return repository.sumAmountUntil(walletId, at)
                .orElse(BigDecimal.ZERO);
    }

    @Override
    public List<LedgerEntry> findByWalletIdUntil(UUID walletId, Instant until) {
        return repository
                .findByWalletIdAndOccurredAtLessThanEqualOrderByOccurredAtAsc(
                        walletId,
                        until
                )
                .stream()
                .map(this::toDomain)
                .toList();
    }


    /* =========================
       Mapping
       ========================= */

    private LedgerEntryEntity toEntity(LedgerEntry entry) {
        return new LedgerEntryEntity(
                UUID.randomUUID(),
                entry.getWalletId(),
                entry.getReferenceId(),
                entry.getAmount(),
                entry.getType(),
                entry.getOccurredAt()
        );
    }

    private LedgerEntry toDomain(LedgerEntryEntity entity) {
        return new LedgerEntry(
                entity.getWalletId(),
                entity.getAmount(),
                entity.getType(),
                entity.getReferenceId(),
                entity.getOccurredAt()
        );
    }
}
