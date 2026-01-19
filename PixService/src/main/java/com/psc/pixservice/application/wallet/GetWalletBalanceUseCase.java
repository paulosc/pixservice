package com.psc.pixservice.application.wallet;

import com.psc.pixservice.domain.wallet.Wallet;
import com.psc.pixservice.domain.wallet.WalletRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class GetWalletBalanceUseCase {

    private final WalletRepository walletRepository;

    public GetWalletBalanceUseCase(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    public Result execute(Query query) {

        Wallet wallet = walletRepository.findById(query.walletId())
                .orElseThrow(() -> new IllegalStateException("Wallet not found"));

        return new Result(
                wallet.getId(),
                wallet.getBalance()
        );
    }

    /* ========= DTOs ========= */

    public record Query(UUID walletId) {}

    public record Result(UUID walletId, BigDecimal balance) {}
}
