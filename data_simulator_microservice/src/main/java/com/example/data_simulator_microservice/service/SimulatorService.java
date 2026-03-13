package com.example.data_simulator_microservice.service;

import com.example.data_simulator_microservice.config.SimulatorProperties;
import com.example.data_simulator_microservice.model.MeasurementMessage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;   // <-- FIXED IMPORT
import java.util.Date;
import java.util.Random;
import java.util.UUID;                 // <-- FIXED IMPORT

@Service
public class SimulatorService {

    private static final Logger log = LoggerFactory.getLogger(SimulatorService.class);

    private final RabbitTemplate rabbit;
    private final SimulatorProperties props;
    private final Random rnd = new Random();

    private TaskScheduler scheduler;

    public SimulatorService(RabbitTemplate rabbit, SimulatorProperties props) {
        this.rabbit = rabbit;
        this.props = props;
    }

    @PostConstruct
    void init() {

        if (props.isFastMode()) {
            log.warn("FAST MODE ENABLED → generating 24 hours instantly");
            runFastMode();
            return;
        }

        ThreadPoolTaskScheduler ts = new ThreadPoolTaskScheduler();
        ts.setPoolSize(1);
        ts.setThreadNamePrefix("simulator-");
        ts.initialize();
        this.scheduler = ts;

        scheduleNextAligned();

        log.info(
                "Simulator started: deviceId={}, periodSeconds={}, baseKw={}, jitterKw={}, rk='{}'",
                props.getDeviceId(),
                props.getPeriodSeconds(),
                props.getBaseKw(),
                props.getJitterKw(),
                props.getRoutingKey()
        );
    }

    private void runFastMode() {

        UUID deviceId = props.getDeviceId();
        int period = props.getPeriodSeconds(); // normally 10 seconds

        Instant now = Instant.now();
        Instant start = now.minus(24, ChronoUnit.HOURS);

        log.warn("FAST MODE: generating telemetry from {} to {}", start, now);

        for (Instant ts = start; ts.isBefore(now); ts = ts.plus(period, ChronoUnit.SECONDS)) {

            ZonedDateTime zdt = ZonedDateTime.ofInstant(ts, ZoneOffset.UTC);
            double kw = profileKw(zdt);

            double hours = period / 3600.0;
            double kwh = round3(kw * hours);

            MeasurementMessage msg = new MeasurementMessage(ts, deviceId, kwh);

            rabbit.convertAndSend(props.getExchange(), props.getRoutingKey(), msg);
        }

        log.warn("FAST MODE COMPLETE → 24 hours of data generated instantly.");
    }

    private void scheduleNextAligned() {
        int p = Math.max(props.getPeriodSeconds(), 10);

        Instant now = Instant.now();
        long epoch = now.getEpochSecond();

        long next = ((epoch / p) + 1) * p;

        scheduler.scheduleAtFixedRate(
                this::generateAndPublish,
                Date.from(Instant.ofEpochSecond(next)),
                p * 1000L
        );
    }

    private void generateAndPublish() {

        Instant ts = Instant.now();
        ZonedDateTime zdt = ZonedDateTime.ofInstant(ts, ZoneOffset.UTC);

        double kw = profileKw(zdt);
        double hours = props.getPeriodSeconds() / 3600.0;
        double kwh = round3(kw * hours);

        MeasurementMessage msg = new MeasurementMessage(ts, props.getDeviceId(), kwh);

        rabbit.convertAndSend(props.getExchange(), props.getRoutingKey(), msg);
    }

    private double profileKw(ZonedDateTime zdtUtc) {

        int h = zdtUtc.getHour();
        double base = props.getBaseKw();
        double evening = base * 1.25;
        double night = base * 0.45;

        double kw;

        if (h < 6) kw = night;
        else if (h < 10) kw = lerp(night, base, (h - 6) / 4.0);
        else if (h < 17) kw = base;
        else if (h < 22) kw = lerp(base, evening, (h - 17) / 5.0);
        else kw = lerp(evening, night, (h - 22) / 2.0);

        double jitter = (rnd.nextDouble() * 2 - 1) * props.getJitterKw();
        return Math.max(kw + jitter, 0.05);
    }

    private static double lerp(double a, double b, double t) {
        return a + (b - a) * clamp01(t);
    }

    private static double clamp01(double t) {
        return Math.max(0, Math.min(1, t));
    }

    private static double round3(double v) {
        return Math.round(v * 1000.0) / 1000.0;
    }
}
