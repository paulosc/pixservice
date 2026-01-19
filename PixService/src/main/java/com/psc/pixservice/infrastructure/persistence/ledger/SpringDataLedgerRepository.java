package com.psc.pixservice.infrastructure.persistence.ledger;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataLedgerRepository
        extends JpaRepository<LedgerEntryEntity, Long> {

    List<LedgerEntryEntity> findByWalletId(UUID walletId);

    @Query("""
        select sum(l.amount)
        from LedgerEntryEntity l
        where l.walletId = :walletId
          and l.occurredAt <= :at
    """)
    Optional<BigDecimal> sumAmountUntil(UUID walletId, Instant at);

    List<LedgerEntryEntity> findByWalletIdAndOccurredAtLessThanEqualOrderByOccurredAtAsc(
            UUID walletId,
            Instant occurredAt
    );

}
