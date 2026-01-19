package com.psc.pixservice.application.wallet;

import java.util.UUID;

public record CreateWalletCommand(
        UUID ownerId
) {
    public CreateWalletCommand {
        if (ownerId == null) {
            throw new IllegalArgumentException("ownerId is required");
        }
    }
}
