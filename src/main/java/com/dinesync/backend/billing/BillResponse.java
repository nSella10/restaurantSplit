package com.dinesync.backend.billing;

import java.math.BigDecimal;
import java.util.List;

public record BillResponse(String sessionId, BigDecimal tipPercent, List<DinerBillLine> diners,
                            BigDecimal tableSubtotal, BigDecimal tableTip, BigDecimal tableTotal) {
}
