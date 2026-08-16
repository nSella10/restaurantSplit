package com.dinesync.backend.session.dto;

import com.dinesync.backend.session.SessionStatus;
import com.dinesync.backend.session.TableSession;

import java.util.List;

public record SessionStateResponse(String id, String pin, String restaurantId, String hostDinerId,
                                    SessionStatus status, List<DinerResponse> diners, List<CartItemResponse> items) {
    public static SessionStateResponse from(TableSession session) {
        return new SessionStateResponse(
                session.getId(),
                session.getPin(),
                session.getRestaurantId(),
                session.getHostDinerId(),
                session.getStatus(),
                session.getDiners().values().stream().map(DinerResponse::from).toList(),
                session.getCartItems().stream().map(CartItemResponse::from).toList());
    }
}
