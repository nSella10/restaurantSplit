package com.dinesync.backend.menu;

import com.dinesync.backend.menu.dto.MenuCategoryResponse;
import com.dinesync.backend.menu.dto.MenuItemResponse;
import com.dinesync.backend.menu.dto.MenuUploadResponse;
import com.dinesync.backend.restaurant.Restaurant;
import com.dinesync.backend.restaurant.RestaurantService;
import com.dinesync.backend.security.AdminAccessGuard;
import com.dinesync.backend.security.AdminPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class MenuService {

    private final MenuCategoryRepository menuCategoryRepository;
    private final MenuItemRepository menuItemRepository;
    private final RestaurantService restaurantService;
    private final CsvMenuParser csvMenuParser;

    public MenuService(MenuCategoryRepository menuCategoryRepository,
                        MenuItemRepository menuItemRepository,
                        RestaurantService restaurantService,
                        CsvMenuParser csvMenuParser) {
        this.menuCategoryRepository = menuCategoryRepository;
        this.menuItemRepository = menuItemRepository;
        this.restaurantService = restaurantService;
        this.csvMenuParser = csvMenuParser;
    }

    public List<MenuCategoryResponse> getMenu(UUID restaurantId) {
        List<MenuCategory> categories = menuCategoryRepository.findByRestaurantIdOrderByDisplayOrderAsc(restaurantId);
        List<MenuItem> items = menuItemRepository.findByRestaurantIdAndActiveTrue(restaurantId);

        Map<UUID, List<MenuItem>> itemsByCategory = items.stream()
                .collect(Collectors.groupingBy(item -> item.getCategory().getId()));

        return categories.stream()
                .map(category -> new MenuCategoryResponse(
                        category.getId(),
                        category.getName(),
                        category.getDisplayOrder(),
                        itemsByCategory.getOrDefault(category.getId(), List.of()).stream()
                                .map(MenuItemResponse::from)
                                .toList()))
                .toList();
    }

    @Transactional
    public MenuUploadResponse uploadMenu(UUID restaurantId, MultipartFile file, AdminPrincipal principal) {
        AdminAccessGuard.requireRestaurantAccess(principal, restaurantId);
        Restaurant restaurant = restaurantService.findById(restaurantId);

        List<CsvMenuParser.ParsedRow> rows;
        try {
            rows = csvMenuParser.parse(file.getInputStream());
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read the uploaded file.", e);
        }

        // Full replace: the CSV is the new source of truth for this restaurant's menu.
        menuItemRepository.deleteAll(menuItemRepository.findByRestaurantIdAndActiveTrue(restaurantId));
        menuCategoryRepository.deleteAll(menuCategoryRepository.findByRestaurantIdOrderByDisplayOrderAsc(restaurantId));

        Map<String, MenuCategory> categoriesByName = new LinkedHashMap<>();
        int itemsCreated = 0;
        for (CsvMenuParser.ParsedRow row : rows) {
            MenuCategory category = categoriesByName.computeIfAbsent(row.category().toLowerCase(), key -> {
                MenuCategory created = MenuCategory.builder()
                        .restaurant(restaurant)
                        .name(row.category())
                        .displayOrder(categoriesByName.size())
                        .build();
                return menuCategoryRepository.save(created);
            });

            MenuItem item = MenuItem.builder()
                    .restaurant(restaurant)
                    .category(category)
                    .name(row.name())
                    .description(row.description())
                    .price(row.price())
                    .active(true)
                    .build();
            menuItemRepository.save(item);
            itemsCreated++;
        }

        return new MenuUploadResponse(categoriesByName.size(), itemsCreated);
    }
}
