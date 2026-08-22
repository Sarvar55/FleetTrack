package com.codems.fleettrack.domain.alert.messaging;

import com.codems.fleettrack.domain.alert.dto.MaintenanceAlertResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MaintenanceAlertSubscriber {

    private static final String ALERT_TOPIC = "/topic/maintenance-alerts";

    private final SimpMessagingTemplate messagingTemplate;

    public void onMessage(MaintenanceAlertResponse alert) {
        messagingTemplate.convertAndSend(ALERT_TOPIC, alert);
    }
}
