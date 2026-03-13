package com.example.device_management_microservice.config;

import org.springframework.amqp.core.ExchangeBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SyncMessagingConfig {
    public static final String EXCHANGE_SYNC       = "em.sync";

    // Device sync (already present)
    public static final String RK_DEVICE_CREATED   = "device.created";
    public static final String RK_DEVICE_DELETED   = "device.deleted";

    // User sync routing keys (needed by DeviceSyncConsumerConfig/UserSyncListener)
    public static final String RK_USER_CREATED     = "user.created";
    public static final String RK_USER_DELETED     = "user.deleted";

    @Bean
    public TopicExchange syncExchange() {
        return ExchangeBuilder.topicExchange(EXCHANGE_SYNC).durable(true).build();
    }
}
