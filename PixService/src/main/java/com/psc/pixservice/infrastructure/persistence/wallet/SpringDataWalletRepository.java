package com.psc.pixservice.infrastructure.persistence.wallet;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataWalletRepository
        extends JpaRepository<WalletEntity, UUID> {

    boolean existsByOwnerId(UUID ownerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select w from WalletEntity w where w.id = :walletId")
    Optional<WalletEntity> findByIdForUpdate(@Param("walletId") UUID walletId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        select w
        from WalletEntity w
        where w.ownerPixKey = :pixKey
    """)
    Optional<WalletEntity> findByOwnerPixKeyForUpdate(
            @Param("pixKey") String pixKey
    );

    boolean existsByOwnerPixKey(String ownerPixKey);
}
