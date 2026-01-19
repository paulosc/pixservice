package com.psc.pixservice.interfaces.rest.pix;

import com.psc.pixservice.application.pix.ProcessPixWebhookUseCase;
import com.psc.pixservice.domain.pix.PixStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/pix/webhook")
public class PixWebhookController {

    private final ProcessPixWebhookUseCase processPixWebhookUseCase;

    public PixWebhookController(ProcessPixWebhookUseCase processPixWebhookUseCase) {
        this.processPixWebhookUseCase = processPixWebhookUseCase;
    }

    /**
     * Endpoint para recebimento de eventos Pix (CONFIRMED / REJECTED).
     * Totalmente idempotente via eventId.
     */
    @PostMapping
    public ResponseEntity<Void> handlePixEvent(
            @RequestBody @Valid PixWebhookRequest request
    ) {

        processPixWebhookUseCase.execute(
                request.endToEndId(),
                request.eventId(),
                request.status(),
                request.occurredAt()
        );

        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    /**
     * DTO de entrada do webhook Pix.
     * Representa fielmente um evento externo.
     */
    public record PixWebhookRequest(

            @NotNull
            UUID endToEndId,

            @NotNull
            UUID eventId,

            @NotNull
            PixStatus status,

            @NotNull
            Instant occurredAt
    ) {
    }
}
