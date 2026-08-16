package com.dinesync.backend.session.dto;

import jakarta.validation.constraints.NotBlank;

public record JoinSessionRequest(
        @NotBlank String pin,
        @NotBlank String name
) {
}
