package com.example.monitoring_microservice.entities;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/*
* HourlyConsumption is a JPA entity that stores one row per device per hour with the total energy (kWh) consumed in that hour.
* It’s a coarser, reporting-friendly aggregate compared to EnergyBucket (which may aggregate every 10s/60s/etc).
* */
@Entity
@Table(name = "hourly_consumption",
        uniqueConstraints = @UniqueConstraint(name = "uk_device_hour", columnNames = {"device_id", "hour_start"}))
public class HourlyConsumption {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "device_id", nullable = false)
    private UUID deviceId;

    @Column(name = "hour_start", nullable = false) // UTC instant of the hour start (truncated to hour)
    private Instant hourStart;

    @Column(name = "total_kwh", nullable = false)
    private double totalKwh = 0.0;

    public HourlyConsumption() {}

    public HourlyConsumption(UUID deviceId, Instant hourStart, double totalKwh) {
        this.deviceId = deviceId;
        this.hourStart = hourStart;
        this.totalKwh = totalKwh;
    }

    public UUID getId() { return id; }
    public UUID getDeviceId() { return deviceId; }
    public void setDeviceId(UUID deviceId) { this.deviceId = deviceId; }
    public Instant getHourStart() { return hourStart; }
    public void setHourStart(Instant hourStart) { this.hourStart = hourStart; }
    public double getTotalKwh() { return totalKwh; }
    public void setTotalKwh(double totalKwh) { this.totalKwh = totalKwh; }
    public void add(double kwh) { this.totalKwh += kwh; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof HourlyConsumption that)) return false;
        return Objects.equals(id, that.id);
    }
    @Override public int hashCode() { return Objects.hashCode(id); }
}
