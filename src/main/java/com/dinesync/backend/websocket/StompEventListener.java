package com.dinesync.backend.websocket;

import com.dinesync.backend.security.StompPrincipal;
import com.dinesync.backend.session.TableSessionService;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@Component
public class StompEventListener {

    private final TableSessionService tableSessionService;

    public StompEventListener(TableSessionService tableSessionService) {
        this.tableSessionService = tableSessionService;
    }

    @EventListener
    public void onDisconnect(SessionDisconnectEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        if (accessor.getUser() instanceof StompPrincipal stompPrincipal) {
            var principal = stompPrincipal.sessionPrincipal();
            tableSessionService.handleDinerDisconnected(principal.sessionId(), principal.dinerId());
        }
    }
}
