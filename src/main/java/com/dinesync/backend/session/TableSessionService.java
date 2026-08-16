package com.dinesync.backend.session;

import com.dinesync.backend.exception.ForbiddenActionException;
import com.dinesync.backend.exception.NotFoundException;
import com.dinesync.backend.menu.MenuItem;
import com.dinesync.backend.menu.MenuItemRepository;
import com.dinesync.backend.restaurant.Restaurant;
import com.dinesync.backend.restaurant.RestaurantService;
import com.dinesync.backend.security.JwtService;
import com.dinesync.backend.security.SessionPrincipal;
import com.dinesync.backend.session.dto.AddItemRequest;
import com.dinesync.backend.session.dto.JoinSessionRequest;
import com.dinesync.backend.session.dto.OpenSessionRequest;
import com.dinesync.backend.session.dto.SessionAuthResponse;
import com.dinesync.backend.session.dto.SessionStateResponse;
import com.dinesync.backend.websocket.SessionEventType;
import com.dinesync.backend.websocket.WsBroadcastService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TableSessionService {

    private static final String JWT_TOKEN_TYPE = "session";

    private final TableSessionRepository repository;
    private final RestaurantService restaurantService;
    private final MenuItemRepository menuItemRepository;
    private final PinGenerator pinGenerator;
    private final JwtService jwtService;
    private final WsBroadcastService broadcastService;
    private final long sessionTokenTtlHours;

    private final Map<String, Object> sessionLocks = new ConcurrentHashMap<>();

    public TableSessionService(TableSessionRepository repository,
                                RestaurantService restaurantService,
                                MenuItemRepository menuItemRepository,
                                PinGenerator pinGenerator,
                                JwtService jwtService,
                                WsBroadcastService broadcastService,
                                @Value("${dinesync.jwt.session-token-ttl-hours}") long sessionTokenTtlHours) {
        this.repository = repository;
        this.restaurantService = restaurantService;
        this.menuItemRepository = menuItemRepository;
        this.pinGenerator = pinGenerator;
        this.jwtService = jwtService;
        this.broadcastService = broadcastService;
        this.sessionTokenTtlHours = sessionTokenTtlHours;
    }

    public SessionAuthResponse openSession(OpenSessionRequest request) {
        Restaurant restaurant = restaurantService.findById(request.restaurantUuid());

        String sessionId = UUID.randomUUID().toString();
        String pin = pinGenerator.generateUnique(repository);
        String hostDinerId = UUID.randomUUID().toString();
        Instant now = Instant.now();

        Diner host = Diner.builder()
                .id(hostDinerId)
                .name(request.hostName())
                .colorHex(DinerColorAssigner.colorFor(0))
                .role(DinerRole.HOST)
                .connected(true)
                .joinedAt(now)
                .build();

        TableSession session = TableSession.builder()
                .id(sessionId)
                .pin(pin)
                .restaurantId(restaurant.getId().toString())
                .hostDinerId(hostDinerId)
                .status(SessionStatus.OPEN)
                .createdAt(now)
                .lastActivityAt(now)
                .build();
        session.getDiners().put(hostDinerId, host);

        repository.save(session);
        repository.savePinIndex(pin, sessionId);

        String token = issueToken(sessionId, hostDinerId, host.getName(), DinerRole.HOST);
        return new SessionAuthResponse(token, sessionId, hostDinerId, pin, DinerRole.HOST, SessionStateResponse.from(session));
    }

    public SessionAuthResponse joinSession(JoinSessionRequest request) {
        String sessionId = repository.findSessionIdByPin(request.pin())
                .orElseThrow(() -> new NotFoundException(
                        "Table code is incorrect or the meal has ended. Verify the code with the host."));

        synchronized (lockFor(sessionId)) {
            TableSession session = repository.findById(sessionId)
                    .orElseThrow(() -> new NotFoundException(
                            "Table code is incorrect or the meal has ended. Verify the code with the host."));

            if (session.getStatus() == SessionStatus.CLOSED) {
                throw new NotFoundException("Table code is incorrect or the meal has ended. Verify the code with the host.");
            }
            if (session.getStatus() == SessionStatus.LOCKED) {
                throw new ForbiddenActionException("This table is no longer accepting new guests.");
            }

            String dinerId = UUID.randomUUID().toString();
            Diner guest = Diner.builder()
                    .id(dinerId)
                    .name(request.name())
                    .colorHex(DinerColorAssigner.colorFor(session.getDiners().size()))
                    .role(DinerRole.GUEST)
                    .connected(true)
                    .joinedAt(Instant.now())
                    .build();
            session.getDiners().put(dinerId, guest);
            touch(session);
            repository.save(session);

            broadcastService.broadcast(session, SessionEventType.DINER_JOINED);

            String token = issueToken(sessionId, dinerId, guest.getName(), DinerRole.GUEST);
            return new SessionAuthResponse(token, sessionId, dinerId, session.getPin(), DinerRole.GUEST, SessionStateResponse.from(session));
        }
    }

    public SessionStateResponse getState(String sessionId, SessionPrincipal principal) {
        TableSession session = requireOwnSession(sessionId, principal);
        return SessionStateResponse.from(session);
    }

    public SessionStateResponse kick(String sessionId, String dinerIdToKick, SessionPrincipal principal) {
        synchronized (lockFor(sessionId)) {
            TableSession session = requireOwnSession(sessionId, principal);
            requireHost(session, principal);

            if (dinerIdToKick.equals(principal.dinerId())) {
                throw new ForbiddenActionException("The host cannot kick themselves.");
            }
            if (session.getDiners().remove(dinerIdToKick) == null) {
                throw new NotFoundException("Diner not found in this table.");
            }
            touch(session);
            repository.save(session);
            broadcastService.broadcast(session, SessionEventType.DINER_KICKED);
            return SessionStateResponse.from(session);
        }
    }

    public SessionStateResponse lock(String sessionId, SessionPrincipal principal) {
        synchronized (lockFor(sessionId)) {
            TableSession session = requireOwnSession(sessionId, principal);
            requireHost(session, principal);
            session.setStatus(SessionStatus.LOCKED);
            touch(session);
            repository.save(session);
            broadcastService.broadcast(session, SessionEventType.SESSION_LOCKED);
            return SessionStateResponse.from(session);
        }
    }

    public SessionStateResponse close(String sessionId, SessionPrincipal principal) {
        synchronized (lockFor(sessionId)) {
            TableSession session = requireOwnSession(sessionId, principal);
            requireHost(session, principal);
            session.setStatus(SessionStatus.CLOSED);
            touch(session);
            repository.save(session);
            broadcastService.broadcast(session, SessionEventType.SESSION_CLOSED);
            return SessionStateResponse.from(session);
        }
    }

    public SessionStateResponse addItem(String sessionId, AddItemRequest request, SessionPrincipal principal) {
        synchronized (lockFor(sessionId)) {
            TableSession session = requireOwnSession(sessionId, principal);
            requireOpen(session);

            MenuItem dish = menuItemRepository.findByIdAndRestaurantId(
                            UUID.fromString(request.dishId()), UUID.fromString(session.getRestaurantId()))
                    .orElseThrow(() -> new NotFoundException("This dish is not on the restaurant's menu."));

            CartItem item = CartItem.builder()
                    .id(UUID.randomUUID().toString())
                    .dishId(dish.getId().toString())
                    .dishName(dish.getName())
                    .price(dish.getPrice())
                    .quantity(request.quantityOrDefault())
                    .shared(request.shared())
                    .addedByDinerId(principal.dinerId())
                    .addedByName(principal.name())
                    .addedAt(Instant.now())
                    .build();
            session.getCartItems().add(item);
            touch(session);
            repository.save(session);

            broadcastService.broadcast(session, SessionEventType.ITEM_ADDED);
            return SessionStateResponse.from(session);
        }
    }

    public SessionStateResponse removeItem(String sessionId, String itemId, SessionPrincipal principal) {
        synchronized (lockFor(sessionId)) {
            TableSession session = requireOwnSession(sessionId, principal);
            requireOpen(session);

            CartItem item = session.getCartItems().stream()
                    .filter(ci -> ci.getId().equals(itemId))
                    .findFirst()
                    .orElseThrow(() -> new NotFoundException("This item is not in the shared cart."));

            boolean isOwnItem = item.getAddedByDinerId().equals(principal.dinerId());
            boolean isHost = principal.dinerId().equals(session.getHostDinerId());
            if (!isOwnItem && !isHost) {
                throw new ForbiddenActionException(item.isShared()
                        ? "Only the person who added the dish can remove it."
                        : "You can only remove dishes you added yourself.");
            }

            session.getCartItems().remove(item);
            touch(session);
            repository.save(session);

            broadcastService.broadcast(session, SessionEventType.ITEM_REMOVED);
            return SessionStateResponse.from(session);
        }
    }

    private void requireOpen(TableSession session) {
        if (session.getStatus() == SessionStatus.CLOSED) {
            throw new ForbiddenActionException("This table's session has been closed.");
        }
    }

    /** Marks a diner offline on WebSocket disconnect; transfers Host if the departing diner was Host. Never deletes the diner. */
    public void handleDinerDisconnected(String sessionId, String dinerId) {
        synchronized (lockFor(sessionId)) {
            repository.findById(sessionId).ifPresent(session -> {
                Diner diner = session.getDiners().get(dinerId);
                if (diner == null || !diner.isConnected()) {
                    return;
                }
                diner.setConnected(false);
                touch(session);

                boolean hostLeft = dinerId.equals(session.getHostDinerId());
                if (hostLeft) {
                    session.getDiners().values().stream()
                            .filter(Diner::isConnected)
                            .filter(d -> !d.getId().equals(dinerId))
                            .min((a, b) -> a.getJoinedAt().compareTo(b.getJoinedAt()))
                            .ifPresent(next -> session.setHostDinerId(next.getId()));
                }

                repository.save(session);
                broadcastService.broadcast(session, hostLeft ? SessionEventType.HOST_TRANSFERRED : SessionEventType.DINER_LEFT);
            });
        }
    }

    public void handleDinerReconnected(String sessionId, String dinerId) {
        synchronized (lockFor(sessionId)) {
            repository.findById(sessionId).ifPresent(session -> {
                Diner diner = session.getDiners().get(dinerId);
                if (diner == null || diner.isConnected()) {
                    return;
                }
                diner.setConnected(true);
                touch(session);
                repository.save(session);
                broadcastService.broadcast(session, SessionEventType.DINER_RECONNECTED);
            });
        }
    }

    TableSession requireOwnSession(String sessionId, SessionPrincipal principal) {
        if (!sessionId.equals(principal.sessionId())) {
            throw new ForbiddenActionException("This token does not grant access to this table.");
        }
        TableSession session = repository.findById(sessionId)
                .orElseThrow(() -> new NotFoundException(
                        "Table code is incorrect or the meal has ended. Verify the code with the host."));
        if (!session.getDiners().containsKey(principal.dinerId())) {
            throw new ForbiddenActionException("You are no longer part of this table.");
        }
        return session;
    }

    private void requireHost(TableSession session, SessionPrincipal principal) {
        if (!principal.dinerId().equals(session.getHostDinerId())) {
            throw new ForbiddenActionException("Only the table host can perform this action.");
        }
    }

    void touch(TableSession session) {
        session.setLastActivityAt(Instant.now());
    }

    void save(TableSession session) {
        repository.save(session);
    }

    Object lockFor(String sessionId) {
        return sessionLocks.computeIfAbsent(sessionId, id -> new Object());
    }

    void broadcast(TableSession session, SessionEventType type) {
        broadcastService.broadcast(session, type);
    }

    private String issueToken(String sessionId, String dinerId, String name, DinerRole role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("type", JWT_TOKEN_TYPE);
        claims.put("sessionId", sessionId);
        claims.put("name", name);
        claims.put("role", role.name());
        return jwtService.generateToken(dinerId, claims, Duration.ofHours(sessionTokenTtlHours));
    }
}
