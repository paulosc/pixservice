package com.psc.pixservice.domain.pix;

import java.time.Instant;

public class PixStateMachine {

    public PixStatus apply(
            PixStatus currentStatus,
            PixEvent event,
            Instant occurredAt
    ) {

        return switch (currentStatus) {
            case PENDING -> applyFromPending(event);
            case CONFIRMED -> applyFromConfirmed(event);
            case REJECTED -> applyFromRejected(event);
        };
    }

    private PixStatus applyFromPending(PixEvent event) {
        return switch (event) {
            case CONFIRMED -> PixStatus.CONFIRMED;
            case REJECTED -> PixStatus.REJECTED;
        };
    }

    private PixStatus applyFromConfirmed(PixEvent event) {
        return switch (event) {
            case CONFIRMED -> PixStatus.CONFIRMED; // idempotente
            case REJECTED ->
                    throw new IllegalStateException("Cannot reject a CONFIRMED Pix transfer");
        };
    }

    private PixStatus applyFromRejected(PixEvent event) {
        return switch (event) {
            case REJECTED -> PixStatus.REJECTED; // idempotente
            case CONFIRMED ->
                    throw new IllegalStateException("Cannot confirm a REJECTED Pix transfer");
        };
    }
}
