package com.example.monitoring_microservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Updated RabbitMQ topology for Monitoring Service (A3)
 * FIXED FOR FAST MODE:
 *  - Ingest queues created in LAZY mode (prevents memory overflow)
 *  - Durable queues guaranteed before load balancer publishes
 *  - No telemetry loss on startup
 */
@Configuration
public class RabbitConfig {

    /* ----------------------------------------------------------
       Exchanges
       ---------------------------------------------------------- */
    public static final String EXCHANGE_EVENTS  = "em.events";
    public static final String EXCHANGE_SYNC    = "em.sync";
    public static final String EXCHANGE_NOTIFY  = "em.notify";
    public static final String EXCHANGE_INGEST  = "em.ingest";
    public static final String EXCHANGE_DLX     = "em.dlx";

    /* ----------------------------------------------------------
       Sync routing keys
       ---------------------------------------------------------- */
    public static final String RK_DEVICE_CREATED = "device.created";
    public static final String RK_DEVICE_DELETED = "device.deleted";

    /* ----------------------------------------------------------
       Sync queues
       ---------------------------------------------------------- */
    public static final String Q_MONITORING_SYNC = "monitoring.sync.q";
    public static final String RK_SYNC_DLQ       = "monitoring.sync.dlq";
    public static final String Q_SYNC_DLQ        = "monitoring.sync.dlq";

    /* ----------------------------------------------------------
       Per-replica ingest queue
       ---------------------------------------------------------- */
    @Value("${monitor.ingest-queue:ingest.replica.1}")
    private String ingestQueueName;

    /* ----------------------------------------------------------
       Exchange declarations
       ---------------------------------------------------------- */
    @Bean
    TopicExchange eventsExchange() {
        return ExchangeBuilder.topicExchange(EXCHANGE_EVENTS).durable(true).build();
    }

    @Bean
    TopicExchange syncExchange() {
        return ExchangeBuilder.topicExchange(EXCHANGE_SYNC).durable(true).build();
    }

    @Bean
    TopicExchange notifyExchange() {
        return ExchangeBuilder.topicExchange(EXCHANGE_NOTIFY).durable(true).build();
    }

    @Bean
    TopicExchange ingestExchange() {
        return ExchangeBuilder.topicExchange(EXCHANGE_INGEST).durable(true).build();
    }

    @Bean
    TopicExchange dlxExchange() {
        return ExchangeBuilder.topicExchange(EXCHANGE_DLX).durable(true).build();
    }

    /* ----------------------------------------------------------
       Sync queue + DLQ
       ---------------------------------------------------------- */
    @Bean
    Queue monitoringSyncQueue() {
        return QueueBuilder.durable(Q_MONITORING_SYNC)
                .withArgument("x-dead-letter-exchange", EXCHANGE_DLX)
                .withArgument("x-dead-letter-routing-key", RK_SYNC_DLQ)
                .withArgument("x-queue-mode", "lazy")   // handle bursts safely
                .build();
    }

    @Bean
    Queue monitoringSyncDLQ() {
        return QueueBuilder.durable(Q_SYNC_DLQ)
                .withArgument("x-queue-mode", "lazy")
                .build();
    }

    @Bean
    Binding deviceCreatedBinding(TopicExchange syncExchange, Queue monitoringSyncQueue) {
        return BindingBuilder.bind(monitoringSyncQueue)
                .to(syncExchange)
                .with(RK_DEVICE_CREATED);
    }

    @Bean
    Binding deviceDeletedBinding(TopicExchange syncExchange, Queue monitoringSyncQueue) {
        return BindingBuilder.bind(monitoringSyncQueue)
                .to(syncExchange)
                .with(RK_DEVICE_DELETED);
    }

    @Bean
    Binding syncDLQBinding(TopicExchange dlxExchange, Queue monitoringSyncDLQ) {
        return BindingBuilder.bind(monitoringSyncDLQ)
                .to(dlxExchange)
                .with(RK_SYNC_DLQ);
    }

    /* ----------------------------------------------------------
       Ingest queue (Load Balancer → Monitoring replica)
       FIXED:
       - lazy queue (prevents OOM during FAST MODE)
       - durable (persists across restarts)
       ---------------------------------------------------------- */
    @Bean
    Queue ingestQueue() {
        return QueueBuilder.durable(ingestQueueName)
                .withArgument("x-queue-mode", "lazy")  // CRITICAL FOR FAST MODE
                .build();
    }

    @Bean
    Binding ingestBinding(TopicExchange ingestExchange, Queue ingestQueue) {
        return BindingBuilder.bind(ingestQueue)
                .to(ingestExchange)
                .with(ingestQueueName);
    }

    /* ----------------------------------------------------------
       Serialization & RabbitTemplate
       ---------------------------------------------------------- */
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory cf, Jackson2JsonMessageConverter conv) {
        RabbitTemplate tpl = new RabbitTemplate(cf);
        tpl.setMessageConverter(conv);
        return tpl;
    }
}
