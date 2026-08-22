package com.codems.fleettrack.domain.alert.messaging;

import static org.mockito.Mockito.verify;

import com.codems.fleettrack.domain.alert.dto.MaintenanceAlertResponse;
import com.codems.fleettrack.domain.alert.entity.MaintenanceAlertType;
import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.messaging.simp.SimpMessagingTemplate;

@ExtendWith(MockitoExtension.class)
class MaintenanceAlertMessagingTests {

    @Mock
    private RedisTemplate<String, MaintenanceAlertResponse> redisTemplate;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @Test
    void publisherShouldSendAlertToRedisChannel() {
        ChannelTopic topic = new ChannelTopic("fleettrack:notifications:maintenance");
        MaintenanceAlertPublisher publisher = new MaintenanceAlertPublisher(redisTemplate, topic);
        MaintenanceAlertResponse alert = alert();

        publisher.publish(alert);

        verify(redisTemplate).convertAndSend("fleettrack:notifications:maintenance", alert);
    }

    @Test
    void subscriberShouldForwardAlertToWebSocket() {
        MaintenanceAlertSubscriber subscriber = new MaintenanceAlertSubscriber(messagingTemplate);
        MaintenanceAlertResponse alert = alert();

        subscriber.onMessage(alert);

        verify(messagingTemplate).convertAndSend("/topic/maintenance-alerts", alert);
    }

    private MaintenanceAlertResponse alert() {
        return new MaintenanceAlertResponse(
                1L,
                2L,
                3L,
                MaintenanceAlertType.UPCOMING,
                LocalDate.of(2026, 8, 29),
                "Maintenance due soon",
                false,
                null,
                Instant.parse("2026-08-22T18:00:00Z")
        );
    }
}
