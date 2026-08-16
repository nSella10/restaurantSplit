package com.dinesync.backend.session.dto;

import com.dinesync.backend.session.Diner;
import com.dinesync.backend.session.DinerRole;

public record DinerResponse(String id, String name, String colorHex, DinerRole role, boolean connected) {
    public static DinerResponse from(Diner diner) {
        return new DinerResponse(diner.getId(), diner.getName(), diner.getColorHex(), diner.getRole(), diner.isConnected());
    }
}
