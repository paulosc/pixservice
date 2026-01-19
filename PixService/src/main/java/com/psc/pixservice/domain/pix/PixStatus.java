package com.psc.pixservice.domain.pix;

public enum PixStatus {
    PENDING,
    CONFIRMED,
    REJECTED;

    public boolean isFinal() {
        return this == CONFIRMED || this == REJECTED;
    }
}
