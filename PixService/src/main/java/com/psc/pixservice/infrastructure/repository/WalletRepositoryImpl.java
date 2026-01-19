package com.psc.pixservice.infrastructure.repository;

import com.psc.pixservice.domain.wallet.Wallet;
import com.psc.pixservice.domain.wallet.WalletRepository;
import com.psc.pixservice.infrastructure.persistence.wallet.SpringDataWalletRepository;
import com.psc.pixservice.infrastructure.persistence.wallet.WalletEntity;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public class WalletRepositoryImpl implements WalletRepository {

    private final SpringDataWalletRepository repository;

    public WalletRepositoryImpl(SpringDataWalletRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Wallet> findById(UUID walletId) {
        return repository.findById(walletId)
                .map(this::toDomain);
    }

    @Override
    public Optional<Wallet> findByIdForUpdate(UUID walletId) {
        return repository.findByIdForUpdate(walletId)
                .map(this::toDomain);
    }

    @Override
    public void save(Wallet wallet) {
        repository.save(toEntity(wallet));
    }

    @Override
    public boolean existsById(UUID walletId) {
        return repository.existsById(walletId);
    }

    @Override
    public boolean existsByOwnerId(UUID ownerId) {
        return repository.existsByOwnerId(ownerId);
    }

    @Override
    public Optional<Wallet> findByOwnerPixKeyForUpdate(String pixKey) {
        return repository
                .findByOwnerPixKeyForUpdate(pixKey)
                .map(this::toDomain);
    }

    @Override
    public boolean existsByOwnerPixKey(String ownerPixKey) {
        return repository.existsByOwnerPixKey(ownerPixKey);
    }

    /* =========================
       Mapping
       ========================= */

    private WalletEntity toEntity(Wallet wallet) {
        return new WalletEntity(
                wallet.getId(),
                wallet.getOwnerId(),
                wallet.getOwnerPixKey(),
                wallet.getBalance(),
                wallet.getCreatedAt(),
                Instant.now()
        );
    }

    private Wallet toDomain(WalletEntity entity) {
        return Wallet.restore(
                entity.getId(),
                entity.getOwnerId(),
                entity.getOwnerPixKey(),
                entity.getBalance(),
                entity.getCreatedAt()
        );
    }

}
