package com.example.websocket_microservice.messaging;

import com.example.websocket_microservice.config.RabbitConfig;
import com.example.websocket_microservice.entities.NotificationEntity;
import com.example.websocket_microservice.repositories.NotificationRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class NotificationListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationListener.class);

    private final SimpMessagingTemplate simp;
    private final NotificationRepository repo;

    public NotificationListener(SimpMessagingTemplate simp,
                                NotificationRepository repo) {
        this.simp = simp;
        this.repo = repo;
    }

    @RabbitListener(queues = RabbitConfig.Q_NOTIFY)
    public void onNotif(Map<String, Object> payload) {

        log.info("[Rabbit -> WS] Overconsumption {}", payload);

        try {
            NotificationEntity entity = NotificationEntity.fromMap(payload);
            repo.save(entity);
        } catch (Exception e) {
            log.error("Failed to persist notification {}", payload, e);
        }

        simp.convertAndSend("/topic/notifications", payload);
    }
}
