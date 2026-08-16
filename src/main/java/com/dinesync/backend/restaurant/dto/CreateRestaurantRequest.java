package com.dinesync.backend.restaurant.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateRestaurantRequest(
        @NotBlank String name,
        String address,
        String phone,
        @Email String email,
        @NotBlank String adminUsername,
        @NotBlank @Size(min = 8, message = "Password must be at least 8 characters") String adminPassword
) {
}
