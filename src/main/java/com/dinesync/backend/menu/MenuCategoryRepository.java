package com.dinesync.backend.menu;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MenuCategoryRepository extends JpaRepository<MenuCategory, UUID> {
    List<MenuCategory> findByRestaurantIdOrderByDisplayOrderAsc(UUID restaurantId);
    Optional<MenuCategory> findByRestaurantIdAndNameIgnoreCase(UUID restaurantId, String name);
}
