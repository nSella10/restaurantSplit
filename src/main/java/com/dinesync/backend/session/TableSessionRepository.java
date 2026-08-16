package com.dinesync.backend.session;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.util.Optional;

@Repository
public class TableSessionRepository {

    private static final String SESSION_KEY_PREFIX = "session:";
    private static final String PIN_KEY_PREFIX = "pin:";

    private final RedisTemplate<String, Object> redisTemplate;
    private final Duration sessionTtl;
    private final Duration pinTtl;

    public TableSessionRepository(RedisTemplate<String, Object> redisTemplate,
                                   @Value("${dinesync.session.ttl-hours}") long sessionTtlHours,
                                   @Value("${dinesync.session.pin-ttl-hours}") long pinTtlHours) {
        this.redisTemplate = redisTemplate;
        this.sessionTtl = Duration.ofHours(sessionTtlHours);
        this.pinTtl = Duration.ofHours(pinTtlHours);
    }

    public Optional<TableSession> findById(String sessionId) {
        Object value = redisTemplate.opsForValue().get(SESSION_KEY_PREFIX + sessionId);
        return Optional.ofNullable((TableSession) value);
    }

    /** Persists the session and refreshes its sliding inactivity TTL. */
    public void save(TableSession session) {
        redisTemplate.opsForValue().set(SESSION_KEY_PREFIX + session.getId(), session, sessionTtl);
    }

    public Optional<String> findSessionIdByPin(String pin) {
        Object value = redisTemplate.opsForValue().get(PIN_KEY_PREFIX + pin);
        return Optional.ofNullable((String) value);
    }

    public boolean pinExists(String pin) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(PIN_KEY_PREFIX + pin));
    }

    /** PIN TTL is fixed (not refreshed on activity) per spec: PINs self-expire ~2h after issue. */
    public void savePinIndex(String pin, String sessionId) {
        redisTemplate.opsForValue().set(PIN_KEY_PREFIX + pin, sessionId, pinTtl);
    }
}
