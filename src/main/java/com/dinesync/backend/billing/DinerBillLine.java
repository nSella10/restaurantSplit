package com.dinesync.backend.billing;

import java.math.BigDecimal;

public record DinerBillLine(String dinerId, String name, BigDecimal ownSubtotal, BigDecimal sharedShare,
                             BigDecimal subtotal, BigDecimal tipAmount, BigDecimal total) {
}
