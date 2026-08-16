package com.dinesync.backend.restaurant;

import com.dinesync.backend.admin.AdminRole;
import com.dinesync.backend.admin.AdminUser;
import com.dinesync.backend.admin.AdminUserRepository;
import com.dinesync.backend.exception.ConflictException;
import com.dinesync.backend.exception.NotFoundException;
import com.dinesync.backend.restaurant.dto.CreateRestaurantRequest;
import com.dinesync.backend.restaurant.dto.CreateRestaurantResponse;
import com.dinesync.backend.restaurant.dto.RestaurantResponse;
import com.dinesync.backend.restaurant.dto.UpdateRestaurantRequest;
import com.dinesync.backend.security.AdminAccessGuard;
import com.dinesync.backend.security.AdminPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;

    public RestaurantService(RestaurantRepository restaurantRepository,
                              AdminUserRepository adminUserRepository,
                              PasswordEncoder passwordEncoder) {
        this.restaurantRepository = restaurantRepository;
        this.adminUserRepository = adminUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public CreateRestaurantResponse createRestaurant(CreateRestaurantRequest request) {
        if (adminUserRepository.existsByUsername(request.adminUsername())) {
            throw new ConflictException("Admin username '" + request.adminUsername() + "' is already taken.");
        }

        Restaurant restaurant = Restaurant.builder()
                .name(request.name())
                .address(request.address())
                .phone(request.phone())
                .email(request.email())
                .build();
        restaurant = restaurantRepository.save(restaurant);

        AdminUser restaurantAdmin = AdminUser.builder()
                .username(request.adminUsername())
                .passwordHash(passwordEncoder.encode(request.adminPassword()))
                .role(AdminRole.RESTAURANT_ADMIN)
                .restaurant(restaurant)
                .build();
        adminUserRepository.save(restaurantAdmin);

        return new CreateRestaurantResponse(RestaurantResponse.from(restaurant), restaurantAdmin.getUsername());
    }

    public RestaurantResponse getById(UUID id) {
        return RestaurantResponse.from(findById(id));
    }

    public RestaurantResponse getByQrToken(UUID qrToken) {
        Restaurant restaurant = restaurantRepository.findByQrToken(qrToken)
                .orElseThrow(() -> new NotFoundException("No restaurant found for this QR code."));
        return RestaurantResponse.from(restaurant);
    }

    @Transactional
    public RestaurantResponse update(UUID id, UpdateRestaurantRequest request, AdminPrincipal principal) {
        Restaurant restaurant = findById(id);
        AdminAccessGuard.requireRestaurantAccess(principal, id);

        restaurant.setName(request.name());
        restaurant.setAddress(request.address());
        restaurant.setPhone(request.phone());
        restaurant.setEmail(request.email());
        return RestaurantResponse.from(restaurant);
    }

    public Restaurant findById(UUID id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Restaurant " + id + " not found."));
    }
}
