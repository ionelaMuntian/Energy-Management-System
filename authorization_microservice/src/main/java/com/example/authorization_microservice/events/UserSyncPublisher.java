package com.example.authorization_microservice.events;

import com.example.authorization_microservice.config.SyncMessagingConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class UserSyncPublisher {

    private final RabbitTemplate rabbit;

    public UserSyncPublisher(RabbitTemplate rabbit) {
        this.rabbit = rabbit;
    }

    public void publishUserCreated(UUID id, String username, String role) {
        rabbit.convertAndSend(
                SyncMessagingConfig.EXCHANGE_SYNC,
                SyncMessagingConfig.RK_USER_CREATED,
                Map.of(
                        "id", id.toString(),
                        "username", username,
                        "role", role
                )
        );
    }

    public void publishUserDeleted(UUID id) {
        rabbit.convertAndSend(
                SyncMessagingConfig.EXCHANGE_SYNC,
                SyncMessagingConfig.RK_USER_DELETED,
                Map.of("id", id.toString())
        );
    }
}
