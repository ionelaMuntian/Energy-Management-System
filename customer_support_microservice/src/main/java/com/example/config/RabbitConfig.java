package com.example.customer_support_microservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@EnableRabbit
@Configuration
public class RabbitConfig {

    public static final String EXCHANGE_CHAT = "em.chat";

    public static final String Q_SUPPORT_IN  = "support.chat.in.q";
    public static final String RK_CHAT_IN    = "chat.incoming";
    public static final String Q_SUPPORT_OUT = "support.chat.out.q";
    public static final String RK_CHAT_OUT   = "chat.reply";

    @Bean
    public TopicExchange chatExchange() {
        return ExchangeBuilder.topicExchange(EXCHANGE_CHAT)
                .durable(true)
                .build();
    }

    @Bean
    public Queue supportInQueue() {
        return QueueBuilder.durable(Q_SUPPORT_IN)
                .build();   // REMOVE x-queue-mode
    }

    @Bean
    public Binding supportInBinding(TopicExchange chatExchange, Queue supportInQueue) {
        return BindingBuilder.bind(supportInQueue)
                .to(chatExchange)
                .with(RK_CHAT_IN);
    }

    @Bean
    public Queue supportOutQueue() {
        return QueueBuilder.durable(Q_SUPPORT_OUT)
                .build();  // REMOVE x-queue-mode
    }

    @Bean
    public Binding supportOutBinding(TopicExchange chatExchange, Queue supportOutQueue) {
        return BindingBuilder.bind(supportOutQueue)
                .to(chatExchange)
                .with(RK_CHAT_OUT);
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory cf,
                                         Jackson2JsonMessageConverter converter) {
        RabbitTemplate tpl = new RabbitTemplate(cf);
        tpl.setMessageConverter(converter);
        return tpl;
    }
}
