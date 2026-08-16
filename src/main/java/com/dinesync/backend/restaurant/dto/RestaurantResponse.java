package com.dinesync.backend.restaurant.dto;

import com.dinesync.backend.restaurant.Restaurant;

import java.util.UUID;

public record RestaurantResponse(UUID id, String name, String address, String phone, String email, UUID qrToken) {

    public static RestaurantResponse from(Restaurant restaurant) {
        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getPhone(),
                restaurant.getEmail(),
                restaurant.getQrToken());
    }
}
