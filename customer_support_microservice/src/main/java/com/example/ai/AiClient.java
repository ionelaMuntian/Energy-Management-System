package com.example.customer_support_microservice.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * AiClient este componenta responsabilă de integrarea cu API-ul OpenAI.
 *
 * Această clasă NU conține logică de business și NU decide când se folosește AI-ul.
 * Rolul ei este exclusiv:
 *  - să trimită cereri către OpenAI
 *  - să gestioneze erori și retry-uri
 *  - să returneze un răspuns sigur sub formă de String
 *
 * Este folosită de Customer Support Microservice pentru generarea
 * răspunsurilor automate în chat.
 */
@Component
public class AiClient {

    /**
     * Flag de configurare care permite activarea / dezactivarea AI-ului
     * fără modificarea codului.
     *
     * Dacă ai.enabled=false, metoda generate() va returna un mesaj static.
     */
    private final boolean enabled;

    /**
     * WebClient este clientul HTTP modern oferit de Spring,
     * utilizat pentru a comunica cu API-ul OpenAI.
     */
    private final WebClient client;

    /**
     * Constructorul configurează WebClient-ul și citește variabilele
     * din application.properties / environment variables.
     *
     * @param enabled   activează sau dezactivează AI-ul
     * @param apiKey    cheia de acces OpenAI
     * @param projectId ID-ul proiectului OpenAI (opțional)
     */
    public AiClient(
            @Value("${ai.enabled:false}") boolean enabled,
            @Value("${openai.api.key:}") String apiKey,
            @Value("${openai.project.id:}") String projectId
    ) {
        this.enabled = enabled;

        // Construim WebClient-ul cu header-ele necesare pentru OpenAI
        WebClient.Builder builder = WebClient.builder()
                .baseUrl("https://api.openai.com/v1")
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", "application/json");

        // Header necesar pentru cheile OpenAI asociate unui proiect
        if (projectId != null && !projectId.isBlank()) {
            builder.defaultHeader("OpenAI-Project", projectId);
        }

        this.client = builder.build();
    }

    /**
     * Metodă generică de retry folosită pentru a trata
     * eroarea HTTP 429 (Too Many Requests).
     *
     * Implementarea:
     *  - încearcă cererea de mai multe ori
     *  - aplică un delay progresiv (backoff)
     *  - aruncă eroarea doar dacă s-a depășit numărul maxim de încercări
     */
    private <T> T withRetry(Supplier<T> supplier) {
        int attempts = 0;
        int maxAttempts = 5;

        while (true) {
            try {
                return supplier.get();
            } catch (WebClientResponseException.TooManyRequests e) {
                attempts++;

                // Delay progresiv: 2s, 4s, 6s, max 8s
                int delay = Math.min(2000 * attempts, 8000);

                System.err.println(
                        "OpenAI 429 Too Many Requests → retrying in " + delay + " ms"
                );

                try {
                    Thread.sleep(delay);
                } catch (InterruptedException ignored) {}

                if (attempts >= maxAttempts) {
                    throw e;
                }
            }
        }
    }

    /**
     * Metoda principală utilizată pentru generarea unui răspuns AI.
     *
     * @param userInput mesajul trimis de utilizator
     * @return răspunsul generat de AI sau un mesaj fallback
     */
    public String generate(String userInput) {

        // Dacă AI-ul este dezactivat din configurare
        if (!enabled) {
            return "AI assistant is disabled.";
        }

        // Construim payload-ul pentru OpenAI Chat Completions API
        Map<String, Object> body = Map.of(
                "model", "gpt-4o-mini",
                "messages", List.of(
                        Map.of(
                                "role", "system",
                                "content", "You are a helpful and concise support assistant."
                        ),
                        Map.of(
                                "role", "user",
                                "content", userInput
                        )
                ),
                "max_tokens", 200,
                "temperature", 0.4
        );

        try {
            // Apelul efectiv către OpenAI, cu retry automat
            Map<String, Object> response = withRetry(() ->
                    client.post()
                            .uri("/chat/completions")
                            .bodyValue(body)
                            .retrieve()
                            .bodyToMono(Map.class)
                            .block()
            );

            // Verificări defensive asupra răspunsului
            if (response == null || !response.containsKey("choices")) {
                return "I'm here to help!";
            }

            List<Map<String, Object>> choices =
                    (List<Map<String, Object>>) response.get("choices");

            Map<String, Object> msg =
                    (Map<String, Object>) choices.get(0).get("message");

            if (msg == null) return "I'm here to help!";

            Object content = msg.get("content");

            // Cazul standard: conținutul este String
            if (content instanceof String s) {
                return s.trim();
            }

            // Caz alternativ: conținutul este listă (structură mai complexă)
            if (content instanceof List<?> list && !list.isEmpty()) {
                Object first = list.get(0);
                if (first instanceof Map<?, ?> m && m.get("text") != null) {
                    return m.get("text").toString().trim();
                }
            }

            return "I'm here to help!";

        } catch (Exception e) {
            // Izolăm complet erorile AI de restul aplicației
            System.err.println("AI ERROR → " + e.getMessage());

            return "The AI assistant is currently unavailable. " +
                    "A support agent will assist you shortly.";
        }
    }
}
