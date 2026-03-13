package com.example.websocket_microservice.dto;

public record ChatMessage(
        String sessionId,
        String userId,
        String username,
        String from,
        String text,
        long timestamp
) {}

