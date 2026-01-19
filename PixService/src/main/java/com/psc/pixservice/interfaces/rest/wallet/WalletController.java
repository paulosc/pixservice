package com.psc.pixservice.interfaces.rest.wallet;

import com.psc.pixservice.application.wallet.CreateWalletUseCase;
import com.psc.pixservice.application.wallet.DepositUseCase;
import com.psc.pixservice.application.wallet.GetWalletBalanceUseCase;
import com.psc.pixservice.application.wallet.WithdrawUseCase;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/wallets")
public class WalletController {

    private final CreateWalletUseCase createWalletUseCase;
    private final GetWalletBalanceUseCase getWalletBalanceUseCase;
    private final DepositUseCase depositUseCase;
    private final WithdrawUseCase withdrawUseCase;

    public WalletController(
            CreateWalletUseCase createWalletUseCase,
            GetWalletBalanceUseCase getWalletBalanceUseCase,
            DepositUseCase depositUseCase,
            WithdrawUseCase withdrawUseCase
    ) {
        this.createWalletUseCase = createWalletUseCase;
        this.getWalletBalanceUseCase = getWalletBalanceUseCase;
        this.depositUseCase = depositUseCase;
        this.withdrawUseCase = withdrawUseCase;
    }

    /* ========= Criar carteira ========= */
    @PostMapping
    public ResponseEntity<WalletResponse> createWallet(@RequestBody @jakarta.validation.Valid CreateWalletRequest request) {

        CreateWalletUseCase.CreateWalletResult result = createWalletUseCase.execute(
                new CreateWalletUseCase.CreateWalletCommand(
                        request.ownerId(),
                        request.ownerPixKey()
                )
        );

        return ResponseEntity.ok(
                new WalletResponse(result.walletId(), result.balance())
        );
    }


    /* ========= Consultar saldo ========= */
    @GetMapping("/{walletId}/balance")
    public ResponseEntity<WalletResponse> getBalance(@PathVariable UUID walletId) {

        GetWalletBalanceUseCase.Result result =
                getWalletBalanceUseCase.execute(
                        new GetWalletBalanceUseCase.Query(walletId)
                );

        return ResponseEntity.ok(
                new WalletResponse(result.walletId(), result.balance())
        );
    }

    /* ========= Depósito ========= */
    @PostMapping("/{walletId}/deposit")
    public ResponseEntity<WalletResponse> deposit(
            @PathVariable UUID walletId,
            @RequestBody AmountRequest request
    ) {
        DepositUseCase.Result result =
                depositUseCase.execute(
                        new DepositUseCase.Command(walletId, request.getAmount())
                );

        return ResponseEntity.ok(
                new WalletResponse(result.walletId(), result.balance())
        );
    }

    /* ========= Saque ========= */
    @PostMapping("/{walletId}/withdraw")
    public ResponseEntity<WalletResponse> withdraw(
            @PathVariable UUID walletId,
            @RequestBody AmountRequest request
    ) {
        WithdrawUseCase.Result result =
                withdrawUseCase.execute(
                        new WithdrawUseCase.Command(walletId, request.getAmount())
                );

        return ResponseEntity.ok(
                new WalletResponse(result.walletId(), result.balance())
        );
    }

    /* ========= DTOs REST ========= */

    public record CreateWalletRequest(
            @NotNull UUID ownerId,
            @NotBlank String ownerPixKey
    ) {}

    public static class AmountRequest {
        private BigDecimal amount;

        public BigDecimal getAmount() {
            return amount;
        }

        public void setAmount(BigDecimal amount) {
            this.amount = amount;
        }
    }

    public static class WalletResponse {
        private final UUID walletId;
        private final BigDecimal balance;

        public WalletResponse(UUID walletId, BigDecimal balance) {
            this.walletId = walletId;
            this.balance = balance;
        }

        public UUID getWalletId() {
            return walletId;
        }

        public BigDecimal getBalance() {
            return balance;
        }
    }
}
