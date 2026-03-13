package com.example.websocket_microservice.repositories;

import com.example.websocket_microservice.entities.ChatEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ChatHistoryRepository extends JpaRepository<ChatEntity, UUID> {

    List<ChatEntity> findBySessionIdOrderByTimestampAsc(UUID sessionId);
}
