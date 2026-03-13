package com.example.device_management_microservice.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeviceSyncConsumerConfig {

    public static final String Q_DEVICE_USER_SYNC = "device.user-sync.q";

    @Bean
    public Queue deviceUserSyncQueue() {
        return QueueBuilder.durable(Q_DEVICE_USER_SYNC).build();
    }

    @Bean
    public Binding bindUserCreated(TopicExchange syncExchange, Queue deviceUserSyncQueue) {
        return BindingBuilder.bind(deviceUserSyncQueue)
                .to(syncExchange)
                .with("user.created");
    }

    @Bean
    public Binding bindUserDeleted(TopicExchange syncExchange, Queue deviceUserSyncQueue) {
        return BindingBuilder.bind(deviceUserSyncQueue)
                .to(syncExchange)
                .with("user.deleted");
    }
}
