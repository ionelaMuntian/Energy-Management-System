package com.example.websocket_microservice.entities;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "ws_notifications")
public class NotificationEntity {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(name = "device_id", nullable = false)
    private UUID deviceId;

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "limit_kwh", nullable = false)
    private double limitKwh;

    @Column(name = "actual_kwh", nullable = false)
    private double actualKwh;

    @Column(name = "bucket_start", nullable = false)
    private Instant bucketStart;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected NotificationEntity() {}

    public NotificationEntity(
            UUID id,
            UUID deviceId,
            UUID userId,
            double limitKwh,
            double actualKwh,
            Instant bucketStart,
            Instant createdAt
    ) {
        this.id = id;
        this.deviceId = deviceId;
        this.userId = userId;
        this.limitKwh = limitKwh;
        this.actualKwh = actualKwh;
        this.bucketStart = bucketStart;
        this.createdAt = createdAt;
    }

    /** Factory method used by NotificationListener */
    public static NotificationEntity fromMap(Map<String, Object> m) {
        return new NotificationEntity(
                UUID.randomUUID(),
                UUID.fromString(m.get("deviceId").toString()),
                m.get("userId") != null ? UUID.fromString(m.get("userId").toString()) : null,
                Double.parseDouble(m.get("limitKwh").toString()),
                Double.parseDouble(m.get("actualKwh").toString()),
                Instant.parse(m.get("bucketStart").toString()),
                Instant.now()
        );
    }

    public UUID getId() { return id; }
    public UUID getDeviceId() { return deviceId; }
    public UUID getUserId() { return userId; }
    public double getLimitKwh() { return limitKwh; }
    public double getActualKwh() { return actualKwh; }
    public Instant getBucketStart() { return bucketStart; }
    public Instant getCreatedAt() { return createdAt; }
}
