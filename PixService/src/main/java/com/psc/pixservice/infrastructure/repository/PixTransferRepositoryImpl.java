package com.psc.pixservice.infrastructure.repository;

import com.psc.pixservice.domain.pix.PixTransfer;
import com.psc.pixservice.domain.pix.PixTransferRepository;
import com.psc.pixservice.infrastructure.persistence.pix.PixTransferEntity;
import com.psc.pixservice.infrastructure.persistence.pix.SpringDataPixTransferRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class PixTransferRepositoryImpl implements PixTransferRepository {

    private final SpringDataPixTransferRepository repository;

    public PixTransferRepositoryImpl(SpringDataPixTransferRepository repository) {
        this.repository = repository;
    }

    @Override
    public void save(PixTransfer transfer) {
        repository.save(toEntity(transfer));
    }

    @Override
    public Optional<PixTransfer> findByEndToEndId(UUID endToEndId) {
        return repository
                .findByEndToEndId(endToEndId)
                .map(this::toDomain);
    }

    @Override
    public Optional<PixTransfer> findByEndToEndIdForUpdate(UUID endToEndId) {
        return repository
                .findByEndToEndIdForUpdate(endToEndId)
                .map(this::toDomain);
    }

    @Override
    public boolean existsByEndToEndId(UUID endToEndId) {
        return repository.existsByEndToEndId(endToEndId);
    }

    /* =========================
       Mapping
       ========================= */

    private PixTransferEntity toEntity(PixTransfer transfer) {
        return new PixTransferEntity(
                transfer.getId(),
                transfer.getFromWalletId(),
                transfer.getToWalletId(),
                transfer.getToPixKey(),
                transfer.getEndToEndId(),
                transfer.getAmount(),
                transfer.getStatus(),
                transfer.getCreatedAt(),
                transfer.getUpdatedAt()
        );
    }

    private PixTransfer toDomain(PixTransferEntity entity) {
        return PixTransfer.restore(
                entity.getId(),
                entity.getFromWalletId(),
                entity.getToWalletId(),
                entity.getToPixKey(),
                entity.getEndToEndId(),
                entity.getAmount(),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
