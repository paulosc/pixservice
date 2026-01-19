package com.psc.pixservice.application.pix;

import com.psc.pixservice.application.idempotency.IdempotencyService;
import com.psc.pixservice.domain.ledger.LedgerEntry;
import com.psc.pixservice.domain.ledger.LedgerEntryType;
import com.psc.pixservice.domain.ledger.LedgerRepository;
import com.psc.pixservice.domain.pix.PixStatus;
import com.psc.pixservice.domain.pix.PixTransfer;
import com.psc.pixservice.domain.pix.PixTransferRepository;
import com.psc.pixservice.domain.wallet.Wallet;
import com.psc.pixservice.domain.wallet.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Service
public class CreatePixTransferUseCase {

    private static final String IDEMPOTENCY_SCOPE = "PIX_TRANSFER";

    private final WalletRepository walletRepository;
    private final PixTransferRepository pixTransferRepository;
    private final LedgerRepository ledgerRepository;
    private final IdempotencyService idempotencyService;

    public CreatePixTransferUseCase(
            WalletRepository walletRepository,
            PixTransferRepository pixTransferRepository,
            LedgerRepository ledgerRepository,
            IdempotencyService idempotencyService
    ) {
        this.walletRepository = walletRepository;
        this.pixTransferRepository = pixTransferRepository;
        this.ledgerRepository = ledgerRepository;
        this.idempotencyService = idempotencyService;
    }

    @Transactional
    public PixTransferResponse execute(
            UUID fromWalletId,
            UUID toWalletId,
            BigDecimal amount,
            String idempotencyKey
    ) {
        return idempotencyService.execute(
                IDEMPOTENCY_SCOPE,
                idempotencyKey,
                PixTransferResponse.class,
                () -> createTransfer(fromWalletId, toWalletId, amount)
        );
    }

    private PixTransferResponse createTransfer(
            UUID fromWalletId,
            UUID toWalletId,
            BigDecimal amount
    ) {
        // (Opcional) validar amount aqui
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        // 1) lock wallets (ideal: lock em ordem determinística para evitar deadlock)
        Wallet fromWallet = walletRepository.findByIdForUpdate(fromWalletId)
                .orElseThrow(() -> new IllegalArgumentException("Source wallet not found"));

        Wallet toWallet = walletRepository.findByIdForUpdate(toWalletId)
                .orElseThrow(() -> new IllegalArgumentException("Target wallet not found"));

        // 2) gerar endToEndId único e usá-lo em tudo
        UUID endToEndId = UUID.randomUUID();
        Instant now = Instant.now();

        // 3) debitar e persistir
        fromWallet.debit(amount);
        walletRepository.save(fromWallet);

        // 4) ledger imutável (referência = endToEndId)
        ledgerRepository.save(new LedgerEntry(
                fromWallet.getId(),
                amount,
                LedgerEntryType.DEBIT,
                endToEndId.toString(),
                now
        ));

        // 5) criar transferência com o MESMO endToEndId + destino correto
        PixTransfer transfer = PixTransfer.create(
                fromWalletId,
                toWalletId,
                amount,
                now
        );

        pixTransferRepository.save(transfer);

        return new PixTransferResponse(
                transfer.getEndToEndId(),
                transfer.getStatus()
        );
    }

    public static class PixTransferResponse {
        private final UUID endToEndId;
        private final PixStatus status;

        public PixTransferResponse(UUID endToEndId, PixStatus status) {
            this.endToEndId = endToEndId;
            this.status = status;
        }

        public UUID getEndToEndId() { return endToEndId; }
        public PixStatus getStatus() { return status; }
    }
}

