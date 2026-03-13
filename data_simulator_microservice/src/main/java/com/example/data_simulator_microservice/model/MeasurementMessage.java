package com.example.data_simulator_microservice.model;

import java.time.Instant;
import java.util.UUID;

public class MeasurementMessage {
    private Instant timestamp;
    private UUID deviceId;
    private double valueKwh;
    public MeasurementMessage() {}
    public MeasurementMessage(Instant timestamp, UUID deviceId, double valueKwh) {
        this.timestamp = timestamp;
        this.deviceId = deviceId;
        this.valueKwh = valueKwh;
    }
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }

    public UUID getDeviceId() { return deviceId; }
    public void setDeviceId(UUID deviceId) { this.deviceId = deviceId; }

    public double getValueKwh() { return valueKwh; }
    public void setValueKwh(double valueKwh) { this.valueKwh = valueKwh; }
}
