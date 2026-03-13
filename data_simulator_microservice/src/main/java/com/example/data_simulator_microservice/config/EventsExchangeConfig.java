package com.example.data_simulator_microservice.config;

import org.springframework.amqp.core.ExchangeBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EventsExchangeConfig {

    @Bean
    public TopicExchange eventsExchange() {
        return ExchangeBuilder.topicExchange("em.events")
                .durable(true)
                .build();
    }
}
