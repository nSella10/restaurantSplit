package com.dinesync.backend.security;

import com.dinesync.backend.session.DinerRole;

public record SessionPrincipal(String sessionId, String dinerId, String name, DinerRole role) {

    public boolean isHost() {
        return role == DinerRole.HOST;
    }
}
