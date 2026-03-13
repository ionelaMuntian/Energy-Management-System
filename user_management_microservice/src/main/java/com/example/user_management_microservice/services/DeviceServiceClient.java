// user_management_microservice/src/main/java/com/example/user_management_microservice/services/DeviceServiceClient.java
package com.example.user_management_microservice.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.UUID;

@Component
public class DeviceServiceClient {

    private static final Logger log = LoggerFactory.getLogger(DeviceServiceClient.class);

    // Accept several variants (property OR raw env) for maximum resilience
    private final String baseUrl;
    private final String internalToken;
    private final WebClient client;

    public DeviceServiceClient(
            WebClient.Builder builder,
            // 1) prefer spring property external.deviceServiceBaseUrl
            // 2) fall back to raw env EXTERNAL_DEVICE_SERVICE_BASE_URL
            // 3) default to the service DNS name in docker network
            @Value("${external.deviceServiceBaseUrl:#{null}}") String pDeviceBase,
            @Value("${EXTERNAL_DEVICE_SERVICE_BASE_URL:#{null}}") String eDeviceBase,

            // same strategy for the shared secret
            @Value("${external.internalToken:#{null}}") String pToken,
            @Value("${EXTERNAL_INTERNAL_TOKEN:#{null}}") String eToken
    ) {
        String resolvedBase = firstNonBlank(pDeviceBase, eDeviceBase, "http://device-service:8080");
        String resolvedToken = firstNonBlank(pToken, eToken, "super-secret");

        this.baseUrl = resolvedBase;
        this.internalToken = resolvedToken;

        this.client = builder
                .baseUrl(this.baseUrl)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();

        // Log once on startup (token masked)
        log.info("[DeviceServiceClient] baseUrl='{}', token='{}***'", this.baseUrl, mask(resolvedToken));
    }

    private static String firstNonBlank(String... vals) {
        for (String v : vals) if (v != null && !v.isBlank()) return v;
        return null;
    }
    private static String mask(String s) { return (s == null || s.length() < 3) ? "***" : s.substring(0, 3); }

    /**
     * Orchestrated unassign (called by user-service before deleting a user).
     * Returns true on any 2xx. Logs status/body on failures.
     */
    public boolean unassignAllForUser(UUID userId) {
        try {
            log.info("[DeviceServiceClient] -> DELETE {}/api/devices/assignments?userId={}", baseUrl, userId);

            Boolean ok = client
                    .delete()
                    .uri(uri -> uri.path("/api/devices/assignments")
                            .queryParam("userId", userId)
                            .build())
                    .header("X-Internal-Token", internalToken)
                    .exchangeToMono((ClientResponse resp) -> {
                        int sc = resp.rawStatusCode();
                        if (resp.statusCode().is2xxSuccessful()) {
                            log.info("[DeviceServiceClient] <- {} OK from device-service", sc);
                            return Mono.just(true);
                        }
                        return resp.bodyToMono(String.class)
                                .defaultIfEmpty("")
                                .map(body -> {
                                    log.warn("[DeviceServiceClient] <- {} from device-service. Body='{}'", sc, body);
                                    return false;
                                });
                    })
                    .timeout(Duration.ofSeconds(8))
                    .onErrorResume(e -> {
                        log.error("[DeviceServiceClient] HTTP call failed", e);
                        return Mono.just(false);
                    })
                    .block();

            return Boolean.TRUE.equals(ok);
        } catch (Exception e) {
            log.error("[DeviceServiceClient] Unexpected failure", e);
            return false;
        }
    }
}
