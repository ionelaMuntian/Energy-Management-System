package com.example.data_simulator_microservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Simulation hyperparameters injected from application.properties or env variables.
 * Supports FAST MODE for accelerated simulation.
 */
@ConfigurationProperties(prefix = "simulator")
public class SimulatorProperties {

    private java.util.UUID deviceId;

    /** Real-time delay between readings (seconds) */
    private int periodSeconds = 600;

    /** Base load (kW) */
    private double baseKw = 1.2;

    /** Random jitter (kW) */
    private double jitterKw = 0.15;

    /** RabbitMQ exchange */
    private String exchange = "em.events";

    /** RabbitMQ routing key */
    private String routingKey = "device.telemetry.reading";

    /** FAST MODE: simulate 24 hours instantly */
    private boolean fastMode = false;

    // ----------------- GETTERS & SETTERS -----------------

    public java.util.UUID getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(java.util.UUID deviceId) {
        this.deviceId = deviceId;
    }

    public int getPeriodSeconds() {
        return periodSeconds;
    }

    public void setPeriodSeconds(int periodSeconds) {
        this.periodSeconds = periodSeconds;
    }

    public double getBaseKw() {
        return baseKw;
    }

    public void setBaseKw(double baseKw) {
        this.baseKw = baseKw;
    }

    public double getJitterKw() {
        return jitterKw;
    }

    public void setJitterKw(double jitterKw) {
        this.jitterKw = jitterKw;
    }

    public String getExchange() {
        return exchange;
    }

    public void setExchange(String exchange) {
        this.exchange = exchange;
    }

    public String getRoutingKey() {
        return routingKey;
    }

    public void setRoutingKey(String routingKey) {
        this.routingKey = routingKey;
    }

    public boolean isFastMode() {
        return fastMode;
    }

    public void setFastMode(boolean fastMode) {
        this.fastMode = fastMode;
    }
}
