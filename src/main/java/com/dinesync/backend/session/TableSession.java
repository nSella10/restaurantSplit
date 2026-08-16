package com.dinesync.backend.session;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TableSession {
    private String id;
    private String pin;
    private String restaurantId;
    private String hostDinerId;
    private SessionStatus status;

    @Builder.Default
    private Map<String, Diner> diners = new LinkedHashMap<>();

    @Builder.Default
    private List<CartItem> cartItems = new ArrayList<>();

    private Instant createdAt;
    private Instant lastActivityAt;
}
