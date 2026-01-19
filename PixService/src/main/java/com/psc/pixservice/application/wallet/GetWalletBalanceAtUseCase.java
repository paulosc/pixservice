package com.psc.pixservice.application.wallet;

import com.psc.pixservice.domain.ledger.LedgerEntry;
import com.psc.pixservice.domain.ledger.LedgerRepository;
import com.psc.pixservice.domain.wallet.WalletRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class GetWalletBalanceAtUseCase {

    private final WalletRepository walletRepository;
    private final LedgerRepository ledgerRepository;

    public GetWalletBalanceAtUseCase(
            WalletRepository walletRepository,
            LedgerRepository ledgerRepository
    ) {
        this.walletRepository = walletRepository;
        this.ledgerRepository = ledgerRepository;
    }

    public GetWalletBalanceAtResult execute(GetWalletBalanceAtQuery query) {

        // 1. Validar existência da carteira
        if (!walletRepository.existsById(query.walletId())) {
            throw new IllegalStateException("Wallet not found");
        }

        // 2. Buscar todas as entradas até o timestamp
        List<LedgerEntry> entries = ledgerRepository
                .findByWalletIdUntil(query.walletId(), query.at());

        // 3. Calcular saldo
        BigDecimal balance = entries.stream()
                .map(LedgerEntry::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new GetWalletBalanceAtResult(
                query.walletId(),
                balance,
                query.at()
        );
    }
}
