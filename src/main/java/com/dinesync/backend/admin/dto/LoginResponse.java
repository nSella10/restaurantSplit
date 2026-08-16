package com.dinesync.backend.admin.dto;

import com.dinesync.backend.admin.AdminRole;

import java.util.UUID;

public record LoginResponse(String token, UUID adminId, String username, AdminRole role, UUID restaurantId) {
}
