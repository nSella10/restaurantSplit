package com.dinesync.backend.security;

import com.dinesync.backend.admin.AdminRole;

import java.util.UUID;

public record AdminPrincipal(UUID adminId, String username, AdminRole role, UUID restaurantId) {

    public boolean isSuperAdmin() {
        return role == AdminRole.SUPER_ADMIN;
    }
}
