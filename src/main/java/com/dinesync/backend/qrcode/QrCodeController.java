package com.dinesync.backend.qrcode;

import com.dinesync.backend.restaurant.Restaurant;
import com.dinesync.backend.restaurant.RestaurantService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/restaurants/{restaurantId}/qrcode")
public class QrCodeController {

    private final QrCodeService qrCodeService;
    private final RestaurantService restaurantService;

    public QrCodeController(QrCodeService qrCodeService, RestaurantService restaurantService) {
        this.qrCodeService = qrCodeService;
        this.restaurantService = restaurantService;
    }

    @GetMapping(produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] getQrCode(@PathVariable UUID restaurantId) {
        Restaurant restaurant = restaurantService.findById(restaurantId);
        return qrCodeService.generatePng(restaurant.getQrToken());
    }
}
