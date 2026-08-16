package com.dinesync.backend.session;

import java.util.List;

/** Assigns a stable "name chip" background color per diner, distinct-looking up to 10 diners at a table. */
public final class DinerColorAssigner {

    private static final List<String> PALETTE = List.of(
            "#2ECC71", "#9B59B6", "#3498DB", "#E67E22", "#E74C3C",
            "#1ABC9C", "#F1C40F", "#34495E", "#EC407A", "#16A085"
    );

    private DinerColorAssigner() {
    }

    public static String colorFor(int joinOrderIndex) {
        return PALETTE.get(joinOrderIndex % PALETTE.size());
    }
}
