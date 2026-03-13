package com.example.monitoring_microservice.messaging;

import com.example.monitoring_microservice.dto.DeviceMeasurement;
import com.example.monitoring_microservice.services.AggregationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * A3-compliant listener:
 * - NO LONGER consumes from "device.telemetry.reading"
 * - Instead consumes from PER-REPLICA ingest queue:
 *
 *     ingest.replica.1
 *     ingest.replica.2
 *     ...
 *
 *   configured via MONITOR_INGEST_QUEUE environment variable.
 */
@Component
public class MeasurementListener {

    private static final Logger log = LoggerFactory.getLogger(MeasurementListener.class);

    private final AggregationService service;

    @Value("${monitor.ingest-queue:ingest.replica.1}")
    private String ingestQueueName;

    public MeasurementListener(AggregationService service) {
        this.service = service;
    }

    /**
     * Listener for the per-replica ingest queue.
     * The value of monitor.ingest-queue is injected from environment
     * so each replica listens to its own queue.
     */
    @RabbitListener(queues = "${monitor.ingest-queue:ingest.replica.1}")
    public void onMeasurement(@Payload DeviceMeasurement m) {
        try {
            service.acceptMeasurement(m);
            log.debug("Measurement accepted from {}: {}", ingestQueueName, m);
        } catch (Exception e) {
            log.error("Failed to process measurement from {}: {}", ingestQueueName, m, e);
            throw e;
        }
    }
}