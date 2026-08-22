package com.codems.fleettrack.common.redis;

import com.codems.fleettrack.domain.alert.dto.MaintenanceAlertResponse;
import com.codems.fleettrack.domain.alert.messaging.MaintenanceAlertSubscriber;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.listener.adapter.MessageListenerAdapter;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import tools.jackson.databind.ObjectMapper;

@Configuration
public class RedisPubSubConfig {

    @Bean
    public ChannelTopic maintenanceAlertTopic(
            @Value("${app.redis.channels.maintenance-alerts}") String channelName
    ) {
        return new ChannelTopic(channelName);
    }

    @Bean
    public JacksonJsonRedisSerializer<MaintenanceAlertResponse> maintenanceAlertSerializer(
            ObjectMapper objectMapper
    ) {
        return new JacksonJsonRedisSerializer<>(objectMapper, MaintenanceAlertResponse.class);
    }

    @Bean
    public RedisTemplate<String, MaintenanceAlertResponse> maintenanceAlertRedisTemplate(
            RedisConnectionFactory connectionFactory,
            JacksonJsonRedisSerializer<MaintenanceAlertResponse> maintenanceAlertSerializer
    ) {
        RedisTemplate<String, MaintenanceAlertResponse> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(StringRedisSerializer.UTF_8);
        template.setValueSerializer(maintenanceAlertSerializer);
        template.afterPropertiesSet();
        return template;
    }

    @Bean
    public MessageListenerAdapter maintenanceAlertListenerAdapter(
            MaintenanceAlertSubscriber subscriber,
            JacksonJsonRedisSerializer<MaintenanceAlertResponse> maintenanceAlertSerializer
    ) {
        MessageListenerAdapter adapter = new MessageListenerAdapter(subscriber, "onMessage");
        adapter.setSerializer(maintenanceAlertSerializer);
        return adapter;
    }

    @Bean
    public RedisMessageListenerContainer redisMessageListenerContainer(
            RedisConnectionFactory connectionFactory,
            MessageListenerAdapter maintenanceAlertListenerAdapter,
            ChannelTopic maintenanceAlertTopic
    ) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener(maintenanceAlertListenerAdapter, maintenanceAlertTopic);
        return container;
    }
}
