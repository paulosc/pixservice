package com.psc.pixservice.infrastructure.persistence.pix;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataPixTransferRepository
        extends JpaRepository<PixTransferEntity, UUID> {

    Optional<PixTransferEntity> findByEndToEndId(UUID endToEndId);

    boolean existsByEndToEndId(UUID endToEndId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PixTransferEntity p where p.endToEndId = :endToEndId")
    Optional<PixTransferEntity> findByEndToEndIdForUpdate(
            @Param("endToEndId") UUID endToEndId
    );
}
