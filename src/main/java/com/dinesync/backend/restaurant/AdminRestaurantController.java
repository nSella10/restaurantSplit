package com.dinesync.backend.restaurant;

import com.dinesync.backend.restaurant.dto.CreateRestaurantRequest;
import com.dinesync.backend.restaurant.dto.CreateRestaurantResponse;
import com.dinesync.backend.restaurant.dto.RestaurantResponse;
import com.dinesync.backend.restaurant.dto.UpdateRestaurantRequest;
import com.dinesync.backend.security.AdminPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/admin/restaurants")
public class AdminRestaurantController {

    private final RestaurantService restaurantService;

    public AdminRestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public CreateRestaurantResponse create(@Valid @RequestBody CreateRestaurantRequest request) {
        return restaurantService.createRestaurant(request);
    }

    @PutMapping("/{id}")
    public RestaurantResponse update(@PathVariable UUID id,
                                      @Valid @RequestBody UpdateRestaurantRequest request,
                                      @AuthenticationPrincipal AdminPrincipal principal) {
        return restaurantService.update(id, request, principal);
    }
}
