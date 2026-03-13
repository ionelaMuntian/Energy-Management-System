package com.example.monitoring_microservice.entities;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/*
* The monitoring microservice receives many small power readings (e.g., every 10 seconds) from RabbitMQ.
* Instead of saving every tiny reading, it groups them into buckets — for example, one record per 10 seconds,
* minute, or hour (depending on configuration).
* */
@Entity
@Table(name = "energy_bucket",
        uniqueConstraints = @UniqueConstraint(name = "uk_device_bucket", columnNames = {"device_id", "bucket_start"}))
public class EnergyBucket {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "device_id", nullable = false)
    private UUID deviceId;

    @Column(name = "bucket_start", nullable = false)
    private Instant bucketStart;

    @Column(name = "kwh", nullable = false)
    private double kwh = 0.0;

    protected EnergyBucket() {}
    public EnergyBucket(UUID deviceId, Instant bucketStart) {
        this.deviceId = deviceId;
        this.bucketStart = bucketStart;
    }

    public UUID getId() { return id; }
    public UUID getDeviceId() { return deviceId; }
    public Instant getBucketStart() { return bucketStart; }
    public double getKwh() { return kwh; }
    public void add(double v) { this.kwh += v; }

    @Override public boolean equals(Object o){ return o instanceof EnergyBucket eb && Objects.equals(id, eb.id); }
    @Override public int hashCode(){ return Objects.hashCode(id); }
}
