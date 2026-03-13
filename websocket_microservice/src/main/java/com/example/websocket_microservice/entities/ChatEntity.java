package com.example.websocket_microservice.entities;

import com.example.websocket_microservice.dto.ChatMessage;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Persistent chat storage used to replay history when a user or admin reconnects.
 */
@Entity
@Table(name = "chat_history")
public class ChatEntity {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(name = "session_id", nullable = false)
    private UUID sessionId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private String username;

    @Column(nullable = false)
    private String sender;  // "client" or "support"

    @Column(nullable = false, length = 2000)
    private String text;

    @Column(name = "timestamp", nullable = false)
    private Instant timestamp;

    protected ChatEntity() {}

    public ChatEntity(UUID id, UUID sessionId, UUID userId,
                      String username, String sender, String text,
                      Instant timestamp) {
        this.id = id;
        this.sessionId = sessionId;
        this.userId = userId;
        this.username = username;
        this.sender = sender;
        this.text = text;
        this.timestamp = timestamp;
    }

    public static ChatEntity fromMessage(ChatMessage m) {
        String sender =
                (m.from() == null || m.from().isBlank())
                        ? "client"     // default fallback
                        : m.from();

        return new ChatEntity(
                UUID.randomUUID(),
                UUID.fromString(m.sessionId()),
                m.userId() != null ? UUID.fromString(m.userId()) : null,
                m.username(),
                sender,        // ✔ ALWAYS VALID
                m.text(),
                Instant.ofEpochMilli(m.timestamp())
        );
    }

    public ChatMessage toMessage() {
        return new ChatMessage(
                sessionId.toString(),
                userId != null ? userId.toString() : null,
                username,
                sender,
                text,
                timestamp.toEpochMilli()
        );
    }

    // ----- Getters (setters optional for JPA) -----
    public UUID getId() { return id; }
    public UUID getSessionId() { return sessionId; }
    public UUID getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getSender() { return sender; }
    public String getText() { return text; }
    public Instant getTimestamp() { return timestamp; }
}
