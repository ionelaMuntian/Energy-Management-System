package com.example.customer_support_microservice.dto;

import com.fasterxml.jackson.annotation.JsonAlias;

public record ChatMessage(

        String sessionId,
        String userId,
        String username,

        @JsonAlias("sender") // accept field name used by websocket-service
        String from,

        String text,
        long timestamp
) {}
