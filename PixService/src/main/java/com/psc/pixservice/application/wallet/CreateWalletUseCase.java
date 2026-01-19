package com.psc.pixservice.application.wallet;

import com.psc.pixservice.domain.wallet.Wallet;
import com.psc.pixservice.domain.wallet.WalletRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Service
public class CreateWalletUseCase {

    private final WalletRepository walletRepository;

    public CreateWalletUseCase(WalletRepository walletRepository) {
        this.walletRepository = Objects.requireNonNull(walletRepository);
    }

    public CreateWalletResult execute(CreateWalletCommand command) {

        // 1. Validação do comando
        if (command == null) {
            throw new IllegalArgumentException("command is required");
        }
        if (command.ownerId() == null) {
            throw new IllegalArgumentException("ownerId is required");
        }
        if (command.ownerPixKey() == null || command.ownerPixKey().isBlank()) {
            throw new IllegalArgumentException("ownerPixKey is required");
        }

        // 2. Regra de negócio: owner só pode ter uma wallet
        if (walletRepository.existsByOwnerId(command.ownerId())) {
            throw new IllegalStateException("Wallet already exists for this owner");
        }

        // (opcional, mas altamente recomendado)
        // Se pixKey deve ser única no sistema, garanta aqui também.
        if (walletRepository.existsByOwnerPixKey(command.ownerPixKey())) {
            throw new IllegalStateException("Wallet already exists for this pixKey");
        }

        // 3. Criar aggregate root
        Wallet wallet = Wallet.create(
                UUID.randomUUID(),
                command.ownerId(),
                command.ownerPixKey(),
                Instant.now()
        );

        // 4. Persistir
        walletRepository.save(wallet);

        // 5. Retornar dados a partir do aggregate em memória
        return new CreateWalletResult(
                wallet.getId(),
                wallet.getOwnerId(),
                wallet.getOwnerPixKey(),
                wallet.getBalance(),
                wallet.getCreatedAt()
        );
    }

    /* =========================
       DTOs
       ========================= */

    public record CreateWalletCommand(
            UUID ownerId,
            String ownerPixKey
    ) {}

    public record CreateWalletResult(
            UUID walletId,
            UUID ownerId,
            String ownerPixKey,
            BigDecimal balance,
            Instant createdAt
    ) {}
}
