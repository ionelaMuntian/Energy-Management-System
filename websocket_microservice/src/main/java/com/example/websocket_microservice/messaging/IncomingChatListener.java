package com.example.websocket_microservice.messaging;

import com.example.websocket_microservice.config.RabbitConfig;
import com.example.websocket_microservice.dto.ChatMessage;
import com.example.websocket_microservice.entities.ChatEntity;
import com.example.websocket_microservice.repositories.ChatHistoryRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class IncomingChatListener {

    private static final Logger log = LoggerFactory.getLogger(IncomingChatListener.class);
    private final ChatHistoryRepository repo;

    public IncomingChatListener(ChatHistoryRepository repo) {
        this.repo = repo;
    }

    @RabbitListener(queues = RabbitConfig.Q_SUPPORT_IN)
    public void onIncoming(ChatMessage msg) {
        try {
            // FORCE sender = client
            ChatMessage fixed = new ChatMessage(
                    msg.sessionId(),
                    msg.userId(),
                    msg.username(),
                    "client",                         // FIX 2
                    msg.text(),
                    msg.timestamp()
            );

            ChatEntity entity = ChatEntity.fromMessage(fixed);
            repo.save(entity);

            log.info("[Rabbit -> WS] Saved CLIENT message {}", fixed);
        } catch (Exception e) {
            log.error("Failed to persist incoming chat message {}", msg, e);
        }
    }
}
