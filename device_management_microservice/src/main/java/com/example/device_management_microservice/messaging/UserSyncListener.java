package com.example.device_management_microservice.messaging;

import com.example.device_management_microservice.config.SyncMessagingConfig;
import com.example.device_management_microservice.entities.UserRef;
import com.example.device_management_microservice.repositories.UserRefRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class UserSyncListener {

    private static final Logger log = LoggerFactory.getLogger(UserSyncListener.class);
    private final UserRefRepository repo;

    public UserSyncListener(UserRefRepository repo) {
        this.repo = repo;
    }

    @RabbitListener(queues = "device.user-sync.q")
    public void onSync(
            @Payload Map<String, Object> payload,
            @Header("amqp_receivedRoutingKey") String rk) {

        String idStr = (String) payload.get("id");
        if (idStr == null) {
            log.warn("Sync message missing id: {}", payload);
            return;
        }

        UUID userId = UUID.fromString(idStr);

        if (SyncMessagingConfig.RK_USER_CREATED.equals(rk)) {
            repo.findById(userId).orElseGet(() -> repo.save(new UserRef(userId)));
            log.info("Upserted UserRef {}", userId);
        }
        else if (SyncMessagingConfig.RK_USER_DELETED.equals(rk)) {
            repo.findById(userId).ifPresent(u -> {
                repo.delete(u);
                log.info("Removed UserRef {}", userId);
            });
        } else {
            log.debug("Ignored sync with rk={}, payload={}", rk, payload);
        }
    }
}
