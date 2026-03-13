// src/main/java/com/example/device_management_microservice/config/RabbitConfig.java
package com.example.device_management_microservice.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    // --- Exchanges ---
    public static final String EXCHANGE_EVENTS = "em.events";   // MUST match publisher
    public static final String EXCHANGE_DLX    = "em.dlx";

    // --- Routing keys ---
    public static final String RK_USER_DELETED      = "user.deleted";
    public static final String RK_DEVICE_TELEMETRY  = "device.telemetry.#";   // optional
    public static final String RK_USER_DELETED_DLQ  = "user.deleted.dlq";     // for dead-letters

    // --- Queues ---
    public static final String Q_USER_DELETED_FOR_DEVICE = "device.user-deleted.q";
    public static final String Q_USER_DELETED_DLQ        = "device.user-deleted.dlq";
    public static final String Q_DEVICE_TELEMETRY        = "device.telemetry.q"; // optional

    // Exchanges
    @Bean TopicExchange eventsExchange() { return ExchangeBuilder.topicExchange(EXCHANGE_EVENTS).durable(true).build(); }
    @Bean TopicExchange dlxExchange()    { return ExchangeBuilder.topicExchange(EXCHANGE_DLX).durable(true).build(); }

    // Main queue (dead-letters to DLX with DLQ routing key)
    @Bean Queue userDeletedQueue() {
        return QueueBuilder.durable(Q_USER_DELETED_FOR_DEVICE)
                .withArgument("x-dead-letter-exchange", EXCHANGE_DLX)
                .withArgument("x-dead-letter-routing-key", RK_USER_DELETED_DLQ)
                .build();
    }

    // Dead-letter queue
    @Bean Queue userDeletedDLQ() { return QueueBuilder.durable(Q_USER_DELETED_DLQ).build(); }

    // Bindings
    @Bean Binding userDeletedBinding(TopicExchange eventsExchange, Queue userDeletedQueue) {
        return BindingBuilder.bind(userDeletedQueue).to(eventsExchange).with(RK_USER_DELETED);
    }

    @Bean Binding userDeletedDLQBinding(TopicExchange dlxExchange, Queue userDeletedDLQ) {
        return BindingBuilder.bind(userDeletedDLQ).to(dlxExchange).with(RK_USER_DELETED_DLQ);
    }

    // optional telemetry wiring
    @Bean Queue deviceTelemetryQueue() { return QueueBuilder.durable(Q_DEVICE_TELEMETRY).build(); }
    @Bean Binding deviceTelemetryBinding(TopicExchange eventsExchange, Queue deviceTelemetryQueue) {
        return BindingBuilder.bind(deviceTelemetryQueue).to(eventsExchange).with(RK_DEVICE_TELEMETRY);
    }

    // NOTE: Do NOT declare Jackson2JsonMessageConverter or RabbitTemplate here.
    // AmqpJacksonConfig already provides them to avoid bean name clashes.
}
