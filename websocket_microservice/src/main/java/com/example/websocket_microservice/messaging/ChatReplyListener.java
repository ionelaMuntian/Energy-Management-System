package com.example.websocket_microservice.messaging;

import com.example.websocket_microservice.config.RabbitConfig;
import com.example.websocket_microservice.dto.ChatMessage;
import com.example.websocket_microservice.entities.ChatEntity;
import com.example.websocket_microservice.repositories.ChatHistoryRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class ChatReplyListener {

    private static final Logger log = LoggerFactory.getLogger(ChatReplyListener.class);

    private final SimpMessagingTemplate simp;
    private final ChatHistoryRepository repo;

    public ChatReplyListener(SimpMessagingTemplate simp, ChatHistoryRepository repo) {
        this.simp = simp;
        this.repo = repo;
    }

    @RabbitListener(queues = RabbitConfig.Q_CHAT_OUT)
    public void onReply(ChatMessage msg) {
        if (msg == null) {
            log.warn("[Rabbit -> WS] Null ChatMessage");
            return;
        }

        log.info("[Rabbit -> WS] Reply sessionId={} from={} text={}",
                msg.sessionId(), msg.from(), msg.text());

        try {
            ChatEntity entity = ChatEntity.fromMessage(msg);
            repo.save(entity);
        } catch (Exception e) {
            log.error("Failed to persist chat message {}", msg, e);
        }

        simp.convertAndSend("/topic/chat." + msg.sessionId(), msg);
        simp.convertAndSend("/topic/chat.admin", msg);
    }
}
