package com.dinesync.backend.restaurant.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UpdateRestaurantRequest(
        @NotBlank String name,
        String address,
        String phone,
        @Email String email
) {
}
