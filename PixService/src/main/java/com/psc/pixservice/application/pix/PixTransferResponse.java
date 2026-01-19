package com.psc.pixservice.application.pix;

import com.psc.pixservice.domain.pix.PixStatus;

import java.util.UUID;

public record PixTransferResponse(
        UUID endToEndId,
        PixStatus status
) {
}
