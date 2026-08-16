package com.dinesync.backend.session.dto;

import com.dinesync.backend.session.DinerRole;

public record SessionAuthResponse(String token, String sessionId, String dinerId, String pin, DinerRole role,
                                   SessionStateResponse state) {
}
