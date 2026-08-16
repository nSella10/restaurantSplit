package com.dinesync.backend.session.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record OpenSessionRequest(
        @NotBlank String restaurantId,
        @NotBlank String hostName
) {
    public UUID restaurantUuid() {
        return UUID.fromString(restaurantId);
    }
}
