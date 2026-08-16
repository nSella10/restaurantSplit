package com.dinesync.backend.security;

import com.dinesync.backend.session.DinerRole;
import com.dinesync.backend.session.TableSessionService;
import io.jsonwebtoken.Claims;
import org.springframework.lang.NonNull;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private static final String TOKEN_TYPE = "session";

    private final JwtService jwtService;
    private final TableSessionService tableSessionService;

    public WebSocketAuthInterceptor(JwtService jwtService, TableSessionService tableSessionService) {
        this.jwtService = jwtService;
        this.tableSessionService = tableSessionService;
    }

    @Override
    public Message<?> preSend(@NonNull Message<?> message, @NonNull MessageChannel channel) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            SessionPrincipal principal = authenticate(accessor)
                    .orElseThrow(() -> new IllegalArgumentException("Missing or invalid session token."));
            accessor.setUser(new StompPrincipal(principal));
            tableSessionService.handleDinerReconnected(principal.sessionId(), principal.dinerId());
        } else if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
            String destination = accessor.getDestination();
            StompPrincipal user = (StompPrincipal) accessor.getUser();
            if (user == null || destination == null
                    || !destination.equals("/topic/table/" + user.sessionPrincipal().sessionId())) {
                throw new IllegalArgumentException("Not authorized to subscribe to this table.");
            }
        }
        return message;
    }

    private Optional<SessionPrincipal> authenticate(StompHeaderAccessor accessor) {
        String header = accessor.getFirstNativeHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            return Optional.empty();
        }
        String token = header.substring(7);
        return jwtService.parseClaims(token)
                .filter(claims -> TOKEN_TYPE.equals(claims.get("type", String.class)))
                .map(this::toPrincipal);
    }

    private SessionPrincipal toPrincipal(Claims claims) {
        return new SessionPrincipal(
                claims.get("sessionId", String.class),
                claims.getSubject(),
                claims.get("name", String.class),
                DinerRole.valueOf(claims.get("role", String.class)));
    }
}
