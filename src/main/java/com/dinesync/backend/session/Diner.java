package com.dinesync.backend.session;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Diner {
    private String id;
    private String name;
    private String colorHex;
    private DinerRole role;
    private boolean connected;
    private Instant joinedAt;
}
