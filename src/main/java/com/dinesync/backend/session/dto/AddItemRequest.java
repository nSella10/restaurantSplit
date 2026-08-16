package com.dinesync.backend.session.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record AddItemRequest(
        @NotBlank String dishId,
        boolean shared,
        @Min(1) Integer quantity
) {
    public int quantityOrDefault() {
        return quantity == null ? 1 : quantity;
    }
}
