package com.example.websocket_microservice.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE_NOTIFY = "em.notify";
    public static final String RK_OVER = "overconsumption";
    public static final String Q_NOTIFY = "ws.notifications.q";

    public static final String EXCHANGE_CHAT = "em.chat";

    public static final String RK_CHAT_OUT = "chat.reply";
    public static final String Q_CHAT_OUT = "ws.chat.reply.q";

    public static final String RK_CHAT_IN = "chat.incoming";
    public static final String Q_SUPPORT_IN = "support.chat.in.q";

    @Bean
    TopicExchange notifyExchange() {
        return ExchangeBuilder.topicExchange(EXCHANGE_NOTIFY).durable(true).build();
    }

    @Bean
    Queue notifyQueue() {
        return QueueBuilder.durable(Q_NOTIFY).build();
    }

    @Bean
    Binding notifyBinding(TopicExchange notifyExchange, Queue notifyQueue) {
        return BindingBuilder.bind(notifyQueue).to(notifyExchange).with(RK_OVER);
    }

    @Bean
    TopicExchange chatExchange() {
        return ExchangeBuilder.topicExchange(EXCHANGE_CHAT).durable(true).build();
    }

    @Bean
    Queue chatOutQueue() {
        return QueueBuilder.durable(Q_CHAT_OUT).build();
    }

    @Bean
    Binding chatOutBinding(TopicExchange chatExchange, Queue chatOutQueue) {
        return BindingBuilder.bind(chatOutQueue).to(chatExchange).with(RK_CHAT_OUT);
    }

}
