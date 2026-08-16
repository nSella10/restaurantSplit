package com.dinesync.backend.websocket;

import com.dinesync.backend.session.TableSession;
import com.dinesync.backend.session.dto.SessionStateResponse;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class WsBroadcastService {

    private final SimpMessagingTemplate messagingTemplate;

    public WsBroadcastService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void broadcast(TableSession session, SessionEventType type) {
        SessionEvent event = new SessionEvent(type, SessionStateResponse.from(session));
        messagingTemplate.convertAndSend("/topic/table/" + session.getId(), event);
    }
}
