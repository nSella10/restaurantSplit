package com.dinesync.backend.websocket;

import com.dinesync.backend.session.dto.SessionStateResponse;

public record SessionEvent(SessionEventType type, SessionStateResponse state) {
}
