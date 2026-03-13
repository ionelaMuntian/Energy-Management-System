// src/main/java/com/example/device_management_microservice/messaging/UserDeletedListener.java
package com.example.device_management_microservice.messaging;

import com.example.device_management_microservice.config.RabbitConfig;
import com.example.device_management_microservice.services.DeviceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

/*
* This class listens for user deletion events from RabbitMQ and reacts by unassigning all devices linked to that
* user inside the device microservice.
*/

@Component
public class UserDeletedListener {

    private static final Logger log = LoggerFactory.getLogger(UserDeletedListener.class);

    private final DeviceService deviceService;

    public UserDeletedListener(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @RabbitListener(queues = RabbitConfig.Q_USER_DELETED_FOR_DEVICE)
    public void onUserDeleted(@Payload Map<String, Object> payload) {
        try {
            Object idRaw = payload.get("userId");
            if (idRaw == null) {
                log.warn("user.deleted event without userId: {}", payload);
                return;
            }
            UUID userId = UUID.fromString(String.valueOf(idRaw));
            deviceService.unassignAllForUser(userId);
            log.info("Processed user.deleted for {}", userId);
        } catch (Exception e) {
            log.error("Failed to process user.deleted: {}", payload, e);
            throw e;
        }
    }
}