package com.codems.fleettrack.domain.alert.messaging;

import com.codems.fleettrack.domain.alert.dto.MaintenanceAlertResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MaintenanceAlertPublisher {

    private final RedisTemplate<String, MaintenanceAlertResponse> maintenanceAlertRedisTemplate;
    private final ChannelTopic maintenanceAlertTopic;

    public void publish(MaintenanceAlertResponse alert) {
        maintenanceAlertRedisTemplate.convertAndSend(maintenanceAlertTopic.getTopic(), alert);
    }
}
