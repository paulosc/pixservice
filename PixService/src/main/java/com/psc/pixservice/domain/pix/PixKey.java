package com.psc.pixservice.domain.pix;

public record PixKey(
        PixKeyType type,
        String value
) {
    public PixKey {
        if (type == null) {
            throw new IllegalArgumentException("PixKeyType is required");
        }
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Pix key value is required");
        }
    }
}
