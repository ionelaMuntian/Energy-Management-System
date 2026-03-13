package com.example.websocket_microservice.config;

import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MessagingConfig configurează infrastructura de comunicare
 * prin RabbitMQ pentru WebSocket Microservice.
 *
 * Rolul acestui microserviciu este:
 *  - să primească mesaje (chat, notificări) din RabbitMQ
 *  - să le trimită mai departe către clienți prin WebSocket (STOMP)
 *
 * Pentru asta este necesar:
 *  - un convertor JSON <-> obiect Java
 *  - un RabbitTemplate configurat corect
 */
@Configuration
public class MessagingConfig {

    /**
     * Jackson2JsonMessageConverter este responsabil de:
     *  - serializarea obiectelor Java în JSON (la trimitere)
     *  - deserializarea JSON-ului în obiecte Java (la recepție)
     *
     * Astfel, microserviciile pot comunica între ele folosind
     * obiecte Java, fără a lucra manual cu JSON.
     */
    @Bean
    public Jackson2JsonMessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /**
     * RabbitTemplate este componenta principală folosită
     * pentru a publica mesaje către RabbitMQ.
     *
     * Este configurat cu:
     *  - ConnectionFactory (conexiunea către broker)
     *  - Jackson2JsonMessageConverter (pentru JSON)
     *
     * Acest template este utilizat în:
     *  - trimiterea mesajelor de chat
     *  - trimiterea notificărilor către clienți
     */
    @Bean
    public RabbitTemplate rabbitTemplate(
            ConnectionFactory cf,
            Jackson2JsonMessageConverter converter
    ) {
        RabbitTemplate tpl = new RabbitTemplate(cf);

        // Setăm convertorul JSON pentru mesaje
        tpl.setMessageConverter(converter);

        return tpl;
    }
}
