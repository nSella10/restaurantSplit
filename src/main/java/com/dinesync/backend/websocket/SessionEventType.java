package com.dinesync.backend.websocket;

public enum SessionEventType {
    DINER_JOINED,
    DINER_LEFT,
    DINER_KICKED,
    DINER_RECONNECTED,
    ITEM_ADDED,
    ITEM_REMOVED,
    HOST_TRANSFERRED,
    SESSION_LOCKED,
    SESSION_CLOSED
}
