package com.example.authorization_microservice.config;

import org.springframework.amqp.core.ExchangeBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SyncMessagingConfig {

    public static final String EXCHANGE_SYNC = "em.sync";
    public static final String RK_USER_CREATED = "user.created";
    public static final String RK_USER_DELETED = "user.deleted";

    @Bean
    public TopicExchange syncExchange() {
        return ExchangeBuilder.topicExchange(EXCHANGE_SYNC)
                .durable(true)
                .build();
    }
}
