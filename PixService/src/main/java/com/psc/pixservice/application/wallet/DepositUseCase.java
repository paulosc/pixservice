package com.psc.pixservice.application.wallet;

import com.psc.pixservice.domain.ledger.LedgerEntry;
import com.psc.pixservice.domain.ledger.LedgerEntryType;
import com.psc.pixservice.domain.ledger.LedgerRepository;
import com.psc.pixservice.domain.wallet.Wallet;
import com.psc.pixservice.domain.wallet.WalletRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Service
public class DepositUseCase {

    private final WalletRepository walletRepository;
    private final LedgerRepository ledgerRepository;

    public DepositUseCase(
            WalletRepository walletRepository,
            LedgerRepository ledgerRepository
    ) {
        this.walletRepository = walletRepository;
        this.ledgerRepository = ledgerRepository;
    }

    @Transactional
    public Result execute(Command command) {
        Wallet wallet = walletRepository.findByIdForUpdate(command.walletId())
                .orElseThrow(() -> new IllegalStateException("Wallet not found"));

        wallet.credit(command.amount());

        walletRepository.save(wallet);

        LedgerEntry entry = new LedgerEntry(
                wallet.getId(),     // walletId como String
                command.amount(),           // valor do depósito
                LedgerEntryType.DEPOSIT,       // tipo de entrada no ledger
                UUID.randomUUID().toString(),  // referência única para esta transação
                Instant.now()                  // timestamp da operação
        );

        // Salva no repositório
        ledgerRepository.save(entry);

        return new Result(wallet.getId(), wallet.getBalance());
    }

    /* ========= DTOs ========= */

    public record Command(UUID walletId, BigDecimal amount) {}

    public record Result(UUID walletId, BigDecimal balance) {}
}
