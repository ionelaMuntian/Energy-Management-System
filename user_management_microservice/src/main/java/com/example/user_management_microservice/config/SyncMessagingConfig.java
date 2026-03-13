package com.example.user_management_microservice.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SyncMessagingConfig {

    public static final String EXCHANGE_SYNC = "em.sync";

    @Bean
    public TopicExchange syncExchange() {
        return ExchangeBuilder.topicExchange(EXCHANGE_SYNC)
                .durable(true)
                .build();
    }

    @Bean
    public Queue userSyncQueue() {
        return QueueBuilder.durable("user.sync.q").build();
    }

    @Bean
    public Binding bindUserCreated(TopicExchange syncExchange, Queue userSyncQueue) {
        return BindingBuilder.bind(userSyncQueue)
                .to(syncExchange)
                .with("user.created");
    }
}
