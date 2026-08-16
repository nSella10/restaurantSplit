package com.dinesync.backend.security;

import com.dinesync.backend.exception.ForbiddenActionException;

import java.util.UUID;

public final class AdminAccessGuard {

    private AdminAccessGuard() {
    }

    /** A Super Admin may manage any restaurant; a Restaurant Admin only their own. */
    public static void requireRestaurantAccess(AdminPrincipal principal, UUID restaurantId) {
        if (principal.isSuperAdmin()) {
            return;
        }
        if (!restaurantId.equals(principal.restaurantId())) {
            throw new ForbiddenActionException("You do not manage this restaurant.");
        }
    }
}
