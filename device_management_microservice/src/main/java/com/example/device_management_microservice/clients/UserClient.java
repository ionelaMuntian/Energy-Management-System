package com.example.device_management_microservice.clients;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.UUID;

@Component
public class UserClient {

    private final WebClient client;

    public UserClient(
            WebClient.Builder builder,
            @Value("${EXTERNAL_USER_SERVICE_BASE_URL:http://user-service:8080}") String baseUrl
    ) {
        this.client = builder
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    /** Calls user-service: GET /api/users/by-email?email=... and returns the profile UUID. */
    public UUID resolveProfileIdByEmail(String email) {
        Map<?, ?> body = client.get()
                .uri(uri -> uri.path("/api/users/by-email").queryParam("email", email).build())
                .retrieve()
                .bodyToMono(Map.class)
                .switchIfEmpty(Mono.error(new IllegalStateException("User not found by email: " + email)))
                .block();

        Object id = (body != null) ? body.get("id") : null;
        if (id == null) {
            throw new IllegalStateException("Profile id missing for email " + email);
        }
        return UUID.fromString(String.valueOf(id));
    }
}
