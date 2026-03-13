package com.example.monitoring_microservice.messaging;

import com.example.monitoring_microservice.config.RabbitConfig;
import com.example.monitoring_microservice.services.AggregationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

/*
* This class, SyncListener, listens for device synchronization messages from RabbitMQ and updates the monitoring service’s
* list of known devices.
*/

@Component
public class SyncListener {
    private static final Logger log = LoggerFactory.getLogger(SyncListener.class);
    private final AggregationService service;
    public SyncListener(AggregationService service) { this.service = service; }
    @RabbitListener(queues = RabbitConfig.Q_MONITORING_SYNC)
    public void onSync(@Payload Map<String, Object> payload,
                       @Header("amqp_receivedRoutingKey") String rk) {
        try {
            Object idVal = payload.getOrDefault("deviceId", payload.get("id"));
            if (idVal == null) {
                log.warn("Sync payload missing deviceId: {}", payload);
                return;
            }
            UUID deviceId = UUID.fromString(String.valueOf(idVal));

            if (RabbitConfig.RK_DEVICE_CREATED.equals(rk)) {
                service.deviceCreated(deviceId);
            } else if (RabbitConfig.RK_DEVICE_DELETED.equals(rk)) {
                service.deviceDeleted(deviceId);
            } else {
                log.debug("Ignored sync rk={} payload={}", rk, payload);
            }
        } catch (Exception e) {
            log.error("Failed to handle sync rk={} payload={}", rk, payload, e);
            throw e;
        }
    }
}
