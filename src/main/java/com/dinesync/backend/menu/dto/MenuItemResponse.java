package com.dinesync.backend.menu.dto;

import com.dinesync.backend.menu.MenuItem;

import java.math.BigDecimal;
import java.util.UUID;

public record MenuItemResponse(UUID id, String name, String description, BigDecimal price, String imageUrl) {

    public static MenuItemResponse from(MenuItem item) {
        return new MenuItemResponse(item.getId(), item.getName(), item.getDescription(), item.getPrice(), item.getImageUrl());
    }
}
