package com.dinesync.backend.restaurant;

import com.dinesync.backend.restaurant.dto.RestaurantResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @GetMapping("/{id}")
    public RestaurantResponse getById(@PathVariable UUID id) {
        return restaurantService.getById(id);
    }

    @GetMapping("/by-qr/{qrToken}")
    public RestaurantResponse getByQrToken(@PathVariable UUID qrToken) {
        return restaurantService.getByQrToken(qrToken);
    }
}
