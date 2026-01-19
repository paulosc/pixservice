package com.psc.pixservice.interfaces.rest.pix;

import com.psc.pixservice.application.pix.CreatePixTransferUseCase;
import com.psc.pixservice.application.pix.CreatePixTransferUseCase.PixTransferResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/pix/transfers")
public class PixTransferController {

    private final CreatePixTransferUseCase createPixTransferUseCase;

    public PixTransferController(CreatePixTransferUseCase createPixTransferUseCase) {
        this.createPixTransferUseCase = createPixTransferUseCase;
    }

    /**
     * PIX OUT — iniciado pelo cliente (front/Postman)
     */
    @PostMapping
    public ResponseEntity<CreatePixTransferResponse> createTransfer(
            @RequestBody @Valid CreatePixTransferRequest request,
            @RequestHeader("Idempotency-Key") String idempotencyKey
    ) {

        PixTransferResponse result = createPixTransferUseCase.execute(
                request.fromWalletId(),
                request.toPixKey(),
                request.amount(),
                idempotencyKey
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(
                new CreatePixTransferResponse(
                        result.getEndToEndId(),
                        result.getStatus().name()
                )
        );
    }

    /* =========================
       DTOs
       ========================= */

    public record CreatePixTransferRequest(
            @NotNull UUID fromWalletId,
            @NotBlank UUID toPixKey,
            @NotNull @Positive BigDecimal amount
    ) { }

    public record CreatePixTransferResponse(
            UUID endToEndId,
            String status
    ) { }
}
