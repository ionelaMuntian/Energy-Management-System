package com.example.websocket_microservice.controllers;

import com.example.websocket_microservice.dto.ChatMessage;
import com.example.websocket_microservice.entities.ChatEntity;
import com.example.websocket_microservice.entities.NotificationEntity;
import com.example.websocket_microservice.repositories.ChatHistoryRepository;
import com.example.websocket_microservice.repositories.NotificationRepository;

import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/ws-api")
public class HistoryController {

    private final ChatHistoryRepository chatRepo;
    private final NotificationRepository notifRepo;
    public HistoryController(ChatHistoryRepository chatRepo,
                             NotificationRepository notifRepo) {
        this.chatRepo = chatRepo;
        this.notifRepo = notifRepo;
    }

    /* ----------------------------------------------------------
     * GET chat history for a given session (userId)
     * ---------------------------------------------------------- */
    @GetMapping("/chat/{sessionId}")
    public List<ChatMessage> history(@PathVariable UUID sessionId) {
        return chatRepo
                .findBySessionIdOrderByTimestampAsc(sessionId)
                .stream()
                .map(ChatEntity::toMessage)
                .collect(Collectors.toList());
    }

    /* ----------------------------------------------------------
     * GET notifications for a user (optional: all if admin)
     * ---------------------------------------------------------- */
    @GetMapping("/notifications")
    public List<NotificationEntity> notifications(
            @RequestParam(required = false) UUID userId) {

        if (userId != null) {
            return notifRepo.findByUserIdOrderByCreatedAtDesc(userId);
        }

        // Admin or fallback: return global notifications
        return notifRepo.findAll()
                .stream()
                .sorted(Comparator.comparing(NotificationEntity::getCreatedAt).reversed())
                .collect(Collectors.toList());
    }
}
