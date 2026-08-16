package com.dinesync.backend.security;

import java.security.Principal;

public record StompPrincipal(SessionPrincipal sessionPrincipal) implements Principal {
    @Override
    public String getName() {
        return sessionPrincipal.dinerId();
    }
}
