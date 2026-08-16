package com.dinesync.backend.billing;

import com.dinesync.backend.session.DinerRole;
import com.dinesync.backend.session.SessionStatus;
import com.dinesync.backend.session.dto.CartItemResponse;
import com.dinesync.backend.session.dto.DinerResponse;
import com.dinesync.backend.session.dto.SessionStateResponse;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class BillServiceTest {

    private final BillService billService = new BillService();

    @Test
    void splitsOwnItemsSharedItemsAndWeightedTip() {
        DinerResponse diner1 = new DinerResponse("d1", "Danny", "#111", DinerRole.HOST, true);
        DinerResponse diner2 = new DinerResponse("d2", "Michal", "#222", DinerRole.GUEST, true);

        CartItemResponse ownItem1 = new CartItemResponse("i1", "dish1", "Burger",
                new BigDecimal("10.00"), 1, false, "d1", "Danny");
        CartItemResponse ownItem2 = new CartItemResponse("i2", "dish2", "Salad",
                new BigDecimal("20.00"), 1, false, "d2", "Michal");
        CartItemResponse sharedItem = new CartItemResponse("i3", "dish3", "Fries",
                new BigDecimal("10.00"), 1, true, "d1", "Danny");

        SessionStateResponse state = new SessionStateResponse("s1", "1234", "r1", "d1", SessionStatus.OPEN,
                List.of(diner1, diner2), List.of(ownItem1, ownItem2, sharedItem));

        BillResponse bill = billService.calculate(state, new BigDecimal("10"));

        DinerBillLine line1 = bill.diners().stream().filter(l -> l.dinerId().equals("d1")).findFirst().orElseThrow();
        DinerBillLine line2 = bill.diners().stream().filter(l -> l.dinerId().equals("d2")).findFirst().orElseThrow();

        assertThat(line1.ownSubtotal()).isEqualByComparingTo("10.00");
        assertThat(line1.sharedShare()).isEqualByComparingTo("5.00");
        assertThat(line1.subtotal()).isEqualByComparingTo("15.00");
        assertThat(line1.tipAmount()).isEqualByComparingTo("1.50");
        assertThat(line1.total()).isEqualByComparingTo("16.50");

        assertThat(line2.ownSubtotal()).isEqualByComparingTo("20.00");
        assertThat(line2.sharedShare()).isEqualByComparingTo("5.00");
        assertThat(line2.subtotal()).isEqualByComparingTo("25.00");
        assertThat(line2.tipAmount()).isEqualByComparingTo("2.50");
        assertThat(line2.total()).isEqualByComparingTo("27.50");

        assertThat(bill.tableSubtotal()).isEqualByComparingTo("40.00");
        assertThat(bill.tableTip()).isEqualByComparingTo("4.00");
        assertThat(bill.tableTotal()).isEqualByComparingTo("44.00");
    }

    @Test
    void sharedCostRemainderIsAbsorbedByLastDinerSoTotalsReconcileExactly() {
        DinerResponse diner1 = new DinerResponse("d1", "A", "#111", DinerRole.HOST, true);
        DinerResponse diner2 = new DinerResponse("d2", "B", "#222", DinerRole.GUEST, true);
        DinerResponse diner3 = new DinerResponse("d3", "C", "#333", DinerRole.GUEST, true);

        CartItemResponse sharedItem = new CartItemResponse("i1", "dish1", "Pizza",
                new BigDecimal("10.00"), 1, true, "d1", "A");

        SessionStateResponse state = new SessionStateResponse("s1", "1234", "r1", "d1", SessionStatus.OPEN,
                List.of(diner1, diner2, diner3), List.of(sharedItem));

        BillResponse bill = billService.calculate(state, BigDecimal.ZERO);

        BigDecimal sumOfShares = bill.diners().stream()
                .map(DinerBillLine::sharedShare)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertThat(sumOfShares).isEqualByComparingTo("10.00");
        assertThat(bill.tableTotal()).isEqualByComparingTo("10.00");
    }

    @Test
    void noDinersProducesZeroBill() {
        SessionStateResponse state = new SessionStateResponse("s1", "1234", "r1", null, SessionStatus.OPEN,
                List.of(), List.of());

        BillResponse bill = billService.calculate(state, new BigDecimal("15"));

        assertThat(bill.diners()).isEmpty();
        assertThat(bill.tableTotal()).isEqualByComparingTo("0.00");
    }
}
