package com.dinesync.backend.session;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartItem {
    private String id;
    private String dishId;
    private String dishName;
    private BigDecimal price;
    private int quantity;
    private boolean shared;
    private String addedByDinerId;
    private String addedByName;
    private Instant addedAt;
}
