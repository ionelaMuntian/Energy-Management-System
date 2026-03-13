package com.example.device_management_microservice.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.UUID;

import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE;

@Component
public class UserServiceClient {

    private static final Logger log = LoggerFactory.getLogger(UserServiceClient.class);

    private final WebClient client;

    public UserServiceClient(
            WebClient.Builder builder,
            @Value("${external.userServiceBaseUrl:http://user-service:8080}") String baseUrl
    ) {
        this.client = builder
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .exchangeStrategies(ExchangeStrategies.builder()
                        .codecs(c -> c.defaultCodecs().maxInMemorySize(256 * 1024))
                        .build())
                .build();
    }

    /** Lightweight existence check (HEAD→GET fallback) — already present in your version */
    public boolean userExists(UUID userId) {
        try {
            Boolean ok = client.head()
                    .uri("/api/users/{id}", userId)
                    .exchangeToMono(resp -> Mono.just(resp.statusCode().is2xxSuccessful()))
                    .timeout(Duration.ofSeconds(3))
                    .onErrorReturn(false)
                    .block();

            if (Boolean.TRUE.equals(ok)) return true;

            ok = client.get()
                    .uri("/api/users/{id}", userId)
                    .exchangeToMono(resp -> Mono.just(resp.statusCode().is2xxSuccessful()))
                    .timeout(Duration.ofSeconds(3))
                    .onErrorReturn(false)
                    .block();

            return Boolean.TRUE.equals(ok);
        } catch (Exception e) {
            return false;
        }
    }

    /** Resolve the User Profile ID by email via user-service `/api/users/by-email?email=...` */
    public UUID resolveProfileIdByEmail(String email) {
        try {
            record UserProfileDetailsDTO(UUID id) { }

            UserProfileDetailsDTO dto = client.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/users/by-email")
                            .queryParam("email", email)
                            .build())
                    .retrieve()
                    .onStatus(s -> s.is4xxClientError(), resp -> {
                        log.warn("user-service returned 4xx for email={}", email);
                        return Mono.error(new ResponseStatusException(NOT_FOUND, "User not found for email"));
                    })
                    .onStatus(s -> s.is5xxServerError(), resp -> {
                        log.error("user-service returned 5xx for email={}", email);
                        return Mono.error(new ResponseStatusException(SERVICE_UNAVAILABLE, "user-service unavailable"));
                    })
                    .bodyToMono(UserProfileDetailsDTO.class)
                    .timeout(Duration.ofSeconds(5))
                    .block();

            if (dto == null || dto.id() == null) {
                throw new ResponseStatusException(NOT_FOUND, "User not found for email");
            }
            return dto.id();
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to resolve profile by email {}", email, e);
            throw new ResponseStatusException(SERVICE_UNAVAILABLE, "user-service unreachable");
        }
    }
}
