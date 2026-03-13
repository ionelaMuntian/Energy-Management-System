package com.example.monitoring_microservice.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration holder for Monitoring Service.
 *
 * FAST MODE FIXES:
 *  - Logs bucket size at startup
 *  - Prevents invalid values (bucket < 1 second)
 */
@Configuration
@ConfigurationProperties(prefix = "monitor")
public class MonitorProps {

    private static final Logger log = LoggerFactory.getLogger(MonitorProps.class);

    /**
     * Size of each aggregation bucket (in seconds).
     * Default = 3600 (1 hour).
     * In FAST MODE docker-compose sets MONITOR_BUCKET_SECONDS=10.
     */
    private long bucketSeconds = 3600;

    public long getBucketSeconds() {
        return bucketSeconds;
    }

    public void setBucketSeconds(long bucketSeconds) {
        this.bucketSeconds = bucketSeconds;
    }

    @PostConstruct
    public void validateAndLog() {
        if (bucketSeconds < 1) {
            log.warn("monitor.bucket-seconds was {}, resetting to 1", bucketSeconds);
            bucketSeconds = 1;
        }

        log.info("[MonitorProps] Aggregation bucket size = {} seconds", bucketSeconds);
    }
}
