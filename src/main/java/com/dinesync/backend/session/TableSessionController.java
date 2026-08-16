package com.dinesync.backend.session;

import com.dinesync.backend.billing.BillResponse;
import com.dinesync.backend.billing.BillService;
import com.dinesync.backend.security.SessionPrincipal;
import com.dinesync.backend.session.dto.AddItemRequest;
import com.dinesync.backend.session.dto.JoinSessionRequest;
import com.dinesync.backend.session.dto.OpenSessionRequest;
import com.dinesync.backend.session.dto.SessionAuthResponse;
import com.dinesync.backend.session.dto.SessionStateResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/sessions")
public class TableSessionController {

    private final TableSessionService tableSessionService;
    private final BillService billService;

    public TableSessionController(TableSessionService tableSessionService, BillService billService) {
        this.tableSessionService = tableSessionService;
        this.billService = billService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SessionAuthResponse open(@Valid @RequestBody OpenSessionRequest request) {
        return tableSessionService.openSession(request);
    }

    @PostMapping("/join")
    public SessionAuthResponse join(@Valid @RequestBody JoinSessionRequest request) {
        return tableSessionService.joinSession(request);
    }

    @GetMapping("/{sessionId}")
    public SessionStateResponse getState(@PathVariable String sessionId,
                                          @AuthenticationPrincipal SessionPrincipal principal) {
        return tableSessionService.getState(sessionId, principal);
    }

    @PostMapping("/{sessionId}/kick/{dinerId}")
    public SessionStateResponse kick(@PathVariable String sessionId,
                                      @PathVariable String dinerId,
                                      @AuthenticationPrincipal SessionPrincipal principal) {
        return tableSessionService.kick(sessionId, dinerId, principal);
    }

    @PostMapping("/{sessionId}/lock")
    public SessionStateResponse lock(@PathVariable String sessionId,
                                      @AuthenticationPrincipal SessionPrincipal principal) {
        return tableSessionService.lock(sessionId, principal);
    }

    @PostMapping("/{sessionId}/close")
    public SessionStateResponse close(@PathVariable String sessionId,
                                       @AuthenticationPrincipal SessionPrincipal principal) {
        return tableSessionService.close(sessionId, principal);
    }

    @PostMapping("/{sessionId}/items")
    @ResponseStatus(HttpStatus.CREATED)
    public SessionStateResponse addItem(@PathVariable String sessionId,
                                         @Valid @RequestBody AddItemRequest request,
                                         @AuthenticationPrincipal SessionPrincipal principal) {
        return tableSessionService.addItem(sessionId, request, principal);
    }

    @DeleteMapping("/{sessionId}/items/{itemId}")
    public SessionStateResponse removeItem(@PathVariable String sessionId,
                                            @PathVariable String itemId,
                                            @AuthenticationPrincipal SessionPrincipal principal) {
        return tableSessionService.removeItem(sessionId, itemId, principal);
    }

    @GetMapping("/{sessionId}/bill")
    public BillResponse getBill(@PathVariable String sessionId,
                                 @RequestParam(defaultValue = "0") BigDecimal tipPercent,
                                 @AuthenticationPrincipal SessionPrincipal principal) {
        SessionStateResponse state = tableSessionService.getState(sessionId, principal);
        return billService.calculate(state, tipPercent);
    }
}
