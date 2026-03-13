package com.example.load_balancer_microservice.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    /* Simulator publishes here */
    public static final String EXCHANGE_EVENTS = "em.events";
    public static final String RK_TELEMETRY = "device.telemetry.reading";

    /* Load balancer receives from this queue */
    public static final String Q_RAW = "telemetry.raw.q";

    /* LB forwards here */
    public static final String EXCHANGE_INGEST = "em.ingest";

    @Bean
    TopicExchange eventsExchange() {
        return ExchangeBuilder.topicExchange(EXCHANGE_EVENTS).durable(true).build();
    }

    @Bean
    Queue rawTelemetryQueue() {
        return QueueBuilder.durable(Q_RAW).build();
    }

    @Bean
    Binding rawTelemetryBinding(TopicExchange eventsExchange, Queue rawTelemetryQueue) {
        return BindingBuilder.bind(rawTelemetryQueue)
                .to(eventsExchange)
                .with(RK_TELEMETRY);
    }

    @Bean
    TopicExchange ingestExchange() {
        return ExchangeBuilder.topicExchange(EXCHANGE_INGEST).durable(true).build();
    }

    /* JSON converter required by @RabbitListener */
    @Bean
    public org.springframework.amqp.support.converter.Jackson2JsonMessageConverter messageConverter() {
        return new org.springframework.amqp.support.converter.Jackson2JsonMessageConverter();
    }
}
