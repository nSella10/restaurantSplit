package com.dinesync.backend.billing;

import com.dinesync.backend.session.dto.CartItemResponse;
import com.dinesync.backend.session.dto.DinerResponse;
import com.dinesync.backend.session.dto.SessionStateResponse;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Splits each diner's bill as: their own (non-shared) items, plus an equal share of every
 * "Share" item, then a tip weighted proportionally to each diner's own subtotal (per spec).
 */
@Service
public class BillService {

    private static final int SCALE = 2;

    public BillResponse calculate(SessionStateResponse state, BigDecimal tipPercent) {
        List<DinerResponse> diners = state.diners();
        if (diners.isEmpty()) {
            return new BillResponse(state.id(), tipPercent, List.of(), zero(), zero(), zero());
        }

        Map<String, BigDecimal> ownSubtotalByDiner = new HashMap<>();
        for (DinerResponse diner : diners) {
            ownSubtotalByDiner.put(diner.id(), zero());
        }

        BigDecimal totalSharedCost = zero();
        for (CartItemResponse item : state.items()) {
            BigDecimal lineTotal = item.price().multiply(BigDecimal.valueOf(item.quantity()));
            if (item.shared()) {
                totalSharedCost = totalSharedCost.add(lineTotal);
            } else {
                ownSubtotalByDiner.merge(item.addedByDinerId(), lineTotal, BigDecimal::add);
            }
        }

        List<String> dinerIds = diners.stream().map(DinerResponse::id).toList();
        Map<String, BigDecimal> sharedShareByDiner = splitEvenly(totalSharedCost, dinerIds);

        List<DinerBillLine> lines = new ArrayList<>();
        BigDecimal tableSubtotal = zero();
        BigDecimal tableTip = zero();
        BigDecimal tableTotal = zero();

        for (int i = 0; i < diners.size(); i++) {
            DinerResponse diner = diners.get(i);
            BigDecimal ownSubtotal = ownSubtotalByDiner.getOrDefault(diner.id(), zero());
            BigDecimal sharedShare = sharedShareByDiner.getOrDefault(dinerIds.get(i), zero());
            BigDecimal subtotal = ownSubtotal.add(sharedShare);
            BigDecimal tipAmount = subtotal.multiply(tipPercent)
                    .divide(BigDecimal.valueOf(100), SCALE, RoundingMode.HALF_UP);
            BigDecimal total = subtotal.add(tipAmount);

            lines.add(new DinerBillLine(diner.id(), diner.name(), ownSubtotal, sharedShare, subtotal, tipAmount, total));
            tableSubtotal = tableSubtotal.add(subtotal);
            tableTip = tableTip.add(tipAmount);
            tableTotal = tableTotal.add(total);
        }

        return new BillResponse(state.id(), tipPercent, lines, tableSubtotal, tableTip, tableTotal);
    }

    /** Distributes {@code total} evenly across {@code dinerIds} to the cent, with any rounding remainder absorbed by the last diner. */
    private Map<String, BigDecimal> splitEvenly(BigDecimal total, List<String> dinerIds) {
        Map<String, BigDecimal> shares = new HashMap<>();
        if (dinerIds.isEmpty()) {
            return shares;
        }
        BigDecimal baseShare = total.divide(BigDecimal.valueOf(dinerIds.size()), SCALE, RoundingMode.HALF_UP);
        BigDecimal assignedSoFar = zero();
        for (int i = 0; i < dinerIds.size() - 1; i++) {
            shares.put(dinerIds.get(i), baseShare);
            assignedSoFar = assignedSoFar.add(baseShare);
        }
        shares.put(dinerIds.get(dinerIds.size() - 1), total.subtract(assignedSoFar));
        return shares;
    }

    private BigDecimal zero() {
        return BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_UP);
    }
}
