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

import java.time.Instant;
import java.util.UUID;

@Service
public class ProcessPixWebhookUseCase {

    private static final String IDEMPOTENCY_SCOPE = "PIX_WEBHOOK";

    private final PixTransferRepository pixTransferRepository;
    private final WalletRepository walletRepository;
    private final LedgerRepository ledgerRepository;
    private final IdempotencyService idempotencyService;

    public ProcessPixWebhookUseCase(
            PixTransferRepository pixTransferRepository,
            WalletRepository walletRepository,
            LedgerRepository ledgerRepository,
            IdempotencyService idempotencyService
    ) {
        this.pixTransferRepository = pixTransferRepository;
        this.walletRepository = walletRepository;
        this.ledgerRepository = ledgerRepository;
        this.idempotencyService = idempotencyService;
    }

    /**
     * Processa eventos Pix de forma idempotente e tolerante a reprocessamento.
     *
     * - eventId garante idempotência
     * - Eventos duplicados não alteram saldo
     * - Eventos fora de ordem são tratados corretamente
     */
    @Transactional
    public void execute(
            UUID endToEndId,
            UUID eventId,
            PixStatus eventStatus,
            Instant occurredAt
    ) {
        idempotencyService.execute(
                IDEMPOTENCY_SCOPE,
                eventId.toString(),
                Void.class,
                () -> {
                    processEvent(endToEndId, eventStatus, occurredAt);
                    return null;
                }
        );
    }

    private void processEvent(
            UUID endToEndId,
            PixStatus eventStatus,
            Instant occurredAt
    ) {

        PixTransfer transfer = pixTransferRepository.findByEndToEndIdForUpdate(endToEndId)
                .orElseThrow(() -> new IllegalArgumentException("PixTransfer not found"));

        if (transfer.getStatus().isFinal()) {
            // Estado final já atingido: nada a fazer
            return;
        }

        switch (eventStatus) {
            case CONFIRMED -> confirmTransfer(transfer, occurredAt);
            case REJECTED -> rejectTransfer(transfer, occurredAt);
            default -> {
                // ignora outros estados
            }
        }
    }

    private void confirmTransfer(PixTransfer transfer, Instant occurredAt) {

        transfer.confirm(occurredAt);

        // 1. Resolver wallet destino a partir da Pix Key
        Wallet toWallet = walletRepository
                .findByOwnerPixKeyForUpdate(transfer.getToPixKey())
                .orElseThrow(() -> new IllegalStateException("Destination wallet not found"));

        // 2. Fixar o vínculo no PixTransfer
        transfer.assignToWallet(toWallet.getId());

        pixTransferRepository.save(transfer);

        // 3. Creditar saldo
        toWallet.credit(transfer.getAmount());
        walletRepository.save(toWallet);

        // 4. Ledger
        ledgerRepository.save(new LedgerEntry(
                toWallet.getId(),
                transfer.getAmount(),
                LedgerEntryType.PIX_CREDIT,
                transfer.getEndToEndId().toString(),
                occurredAt
        ));
    }

    private void rejectTransfer(PixTransfer transfer, Instant occurredAt) {

        transfer.reject(occurredAt);
        pixTransferRepository.save(transfer);

        Wallet fromWallet = walletRepository.findByIdForUpdate(transfer.getFromWalletId())
                .orElseThrow(() -> new IllegalStateException("Source wallet not found"));

        fromWallet.credit(transfer.getAmount());
        walletRepository.save(fromWallet);

        ledgerRepository.save(new LedgerEntry(
                fromWallet.getId(),
                transfer.getAmount(),
                LedgerEntryType.REVERSAL,
                transfer.getEndToEndId().toString(),
                occurredAt
        ));

    }
}
