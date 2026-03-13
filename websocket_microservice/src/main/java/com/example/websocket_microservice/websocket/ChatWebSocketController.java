// src/main/java/com/example/websocket_microservice/websocket/ChatWebSocketController.java
package com.example.websocket_microservice.websocket;

import com.example.websocket_microservice.config.RabbitConfig;
import com.example.websocket_microservice.dto.ChatMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;

@Controller
public class ChatWebSocketController {

    private static final Logger log = LoggerFactory.getLogger(ChatWebSocketController.class);

    private final RabbitTemplate rabbit;

    public ChatWebSocketController(RabbitTemplate rabbit) {
        this.rabbit = rabbit;
    }

    @MessageMapping("/chat.send")
    public void send(ChatMessage msg) {

        if (msg == null) {
            log.warn("[WS -> Rabbit] Null ChatMessage");
            return;
        }

        String from = (msg.from() == null || msg.from().isBlank()) ? "client" : msg.from().trim();
        boolean isSupport = from.equalsIgnoreCase("support");

        // username fallback
        String username = (msg.username() == null || msg.username().isBlank())
                ? (isSupport ? "support" : "unknown")
                : msg.username();

        long ts = msg.timestamp() > 0 ? msg.timestamp() : System.currentTimeMillis();

        // DO NOT overwrite 'from' anymore
        ChatMessage normalized = new ChatMessage(
                msg.sessionId(),
                msg.userId(),
                username,
                isSupport ? "support" : "client",
                msg.text(),
                ts
        );

        String rk = isSupport ? RabbitConfig.RK_CHAT_OUT : RabbitConfig.RK_CHAT_IN;

        log.info("[WS -> Rabbit] sender={} rk={} sessionId={} userId={} text={}",
                normalized.from(), rk, normalized.sessionId(), normalized.userId(), normalized.text());

        rabbit.convertAndSend(
                RabbitConfig.EXCHANGE_CHAT,
                rk,
                normalized
        );
    }
}
