package com.example.device_management_microservice.events;

import com.example.device_management_microservice.config.SyncMessagingConfig;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

/*
* This class is the publisher for device synchronization events.
* It’s used by the device microservice to announce changes to other microservices (like monitoring-service or user-service) via RabbitMQ.
*/
@Component
public class DeviceSyncPublisher {
    private final RabbitTemplate rabbit;
    private final TopicExchange syncExchange;
    public DeviceSyncPublisher(RabbitTemplate rabbit, TopicExchange syncExchange) {
        this.rabbit = rabbit;
        this.syncExchange = syncExchange;
    }
    public void publishDeviceCreated(UUID deviceId, String name, String address) {
        rabbit.convertAndSend(
                syncExchange.getName(),
                SyncMessagingConfig.RK_DEVICE_CREATED,
                Map.of(
                        "deviceId", deviceId.toString(),
                        "name", name,
                        "address", address
                )
        );
    }

    public void publishDeviceDeleted(UUID deviceId) {
        rabbit.convertAndSend(
                syncExchange.getName(),
                SyncMessagingConfig.RK_DEVICE_DELETED,
                Map.of("deviceId", deviceId.toString())
        );
    }
}