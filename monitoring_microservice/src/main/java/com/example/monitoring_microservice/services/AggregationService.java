package com.example.monitoring_microservice.services;

import com.example.monitoring_microservice.config.MonitorProps;
import com.example.monitoring_microservice.dto.DeviceMeasurement;
import com.example.monitoring_microservice.dto.OverconsumptionNotification;

import com.example.monitoring_microservice.entities.DeviceRef;
import com.example.monitoring_microservice.entities.HourlyConsumption;

import com.example.monitoring_microservice.messaging.NotificationPublisher;
import com.example.monitoring_microservice.repositories.DeviceRefRepository;
import com.example.monitoring_microservice.repositories.HourlyConsumptionRepository;

import jakarta.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AggregationService {

    private static final Logger log = LoggerFactory.getLogger(AggregationService.class);

    private final DeviceRefRepository deviceRefRepo;
    private final HourlyConsumptionRepository hourlyRepo;
    private final MonitorProps props;
    private final NotificationPublisher notificationPublisher;
    private final MonitoringStatsService statsService;

    // WebClient for device-service
    private final WebClient deviceClient = WebClient.create("http://device-service:8080");

    // Cache to avoid hammering device-service in FAST MODE
    private final Map<UUID, Double> deviceLimitCache = new ConcurrentHashMap<>();
    private final Map<UUID, UUID>  deviceUserCache  = new ConcurrentHashMap<>();

    private long bucketSeconds;

    public AggregationService(
            DeviceRefRepository deviceRefRepo,
            HourlyConsumptionRepository hourlyRepo,
            MonitorProps props,
            NotificationPublisher notificationPublisher,
            MonitoringStatsService statsService
    ) {
        this.deviceRefRepo = deviceRefRepo;
        this.hourlyRepo = hourlyRepo;
        this.props = props;
        this.notificationPublisher = notificationPublisher;
        this.statsService = statsService;
    }

    @PostConstruct
    void init() {
        this.bucketSeconds = props.getBucketSeconds();
        log.info("[AggregationService] Using bucket size = {} seconds", bucketSeconds);
    }

    /* ============================================================
                         MAIN INGESTION
       ============================================================ */
    @Transactional
    public void acceptMeasurement(DeviceMeasurement m) {

        statsService.registerIngestionEvent(); // throughput counter

        UUID deviceId = m.deviceId();
        double kwh    = m.measurementValueKwh();
        Instant ts    = m.timestamp();

        // Ensure DeviceRef exists
        deviceRefRepo.findById(deviceId)
                .orElseGet(() -> deviceRefRepo.save(new DeviceRef(deviceId)));

        /* ==========================================
           Compute BUCKET START (UTC)
           ========================================== */
        long bucketEpoch = (ts.getEpochSecond() / bucketSeconds) * bucketSeconds;
        Instant bucketStart = Instant.ofEpochSecond(bucketEpoch);

        /* ==========================================
           HOURLY aggregation (strict UTC)
           ========================================== */
        Instant hourStart = ts.atOffset(ZoneOffset.UTC)
                .truncatedTo(ChronoUnit.HOURS)
                .toInstant();

        HourlyConsumption hourly = hourlyRepo
                .findByDeviceIdAndHourStart(deviceId, hourStart)
                .orElseGet(() -> new HourlyConsumption(deviceId, hourStart, 0.0));

        double before = hourly.getTotalKwh();
        hourly.add(kwh);          // add new consumption
        hourlyRepo.save(hourly);  // persist update

        /* ==========================================
           Resolve consumption limit (cached)
           ========================================== */
        double limitKwh = deviceLimitCache.computeIfAbsent(deviceId, this::resolveLimitKwh);

        /* ==========================================
           Overconsumption detection
           ========================================== */
        double now = hourly.getTotalKwh();

        if (before <= limitKwh && now > limitKwh) {

            UUID userId = deviceUserCache.computeIfAbsent(deviceId, this::resolveUserId);

            OverconsumptionNotification notif = new OverconsumptionNotification(
                    deviceId,
                    userId,
                    limitKwh,
                    now,
                    bucketStart
            );

            // Store in admin stats
            statsService.registerAlert(deviceId, userId, limitKwh, now, bucketStart);

            // Publish notification to websocket (RabbitMQ relay)
            notificationPublisher.publish(notif);

            log.warn("ALERT: device {} exceeded limit {} → {} kWh at {}",
                    deviceId, limitKwh, now, bucketStart);
        }
    }

    /* ============================================================
                          DEVICE SYNC CALLBACKS
       ============================================================ */
    @Transactional
    public void deviceCreated(UUID deviceId) {
        deviceRefRepo.findById(deviceId)
                .orElseGet(() -> deviceRefRepo.save(new DeviceRef(deviceId)));
        deviceLimitCache.remove(deviceId);
        deviceUserCache.remove(deviceId);
        log.info("DeviceRef created: {}", deviceId);
    }

    @Transactional
    public void deviceDeleted(UUID deviceId) {
        deviceRefRepo.findById(deviceId).ifPresent(deviceRefRepo::delete);
        deviceLimitCache.remove(deviceId);
        deviceUserCache.remove(deviceId);
        log.info("DeviceRef removed: {}", deviceId);
    }

    /* ============================================================
                        DEVICE LOOKUPS (cached)
       ============================================================ */
    private double resolveLimitKwh(UUID deviceId) {
        try {
            Map<?,?> dev = deviceClient.get()
                    .uri("/api/devices/{id}", deviceId)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (dev == null) return Double.MAX_VALUE;

            Object max = dev.get("maxConsumption");
            if (max == null) return Double.MAX_VALUE;

            return Double.parseDouble(max.toString()) / 1000.0; // convert W → kWh
        }
        catch (Exception e) {
            log.error("resolveLimitKwh failed for {}", deviceId, e);
            return Double.MAX_VALUE;
        }
    }

    private UUID resolveUserId(UUID deviceId) {
        try {
            Map<?,?> dev = deviceClient.get()
                    .uri("/api/devices/{id}", deviceId)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (dev == null) return null;

            Object uid = dev.get("userId");
            return (uid != null) ? UUID.fromString(uid.toString()) : null;
        }
        catch (Exception e) {
            log.error("resolveUserId failed for {}", deviceId, e);
            return null;
        }
    }
}
