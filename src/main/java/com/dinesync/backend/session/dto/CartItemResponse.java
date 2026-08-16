package com.dinesync.backend.session.dto;

import com.dinesync.backend.session.CartItem;

import java.math.BigDecimal;

public record CartItemResponse(String id, String dishId, String dishName, BigDecimal price, int quantity,
                                boolean shared, String addedByDinerId, String addedByName) {
    public static CartItemResponse from(CartItem item) {
        return new CartItemResponse(item.getId(), item.getDishId(), item.getDishName(), item.getPrice(),
                item.getQuantity(), item.isShared(), item.getAddedByDinerId(), item.getAddedByName());
    }
}
