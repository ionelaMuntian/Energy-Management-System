package com.example.user_management_microservice.messaging;

import com.example.user_management_microservice.repositories.UserRepository;
import com.example.user_management_microservice.entities.UserProfile;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
public class UserSyncListener {

    private static final Logger log = LoggerFactory.getLogger(UserSyncListener.class);

    private final UserRepository repo;

    public UserSyncListener(UserRepository repo) {
        this.repo = repo;
    }

    @RabbitListener(queues = "user.sync.q")
    public void onUserSync(@Payload Map<String, Object> payload) {
        log.info("Received user.created sync payload {}", payload);

        try {
            String id = (String) payload.get("id");
            String username = (String) payload.get("username");
            String role = (String) payload.get("role");

            if (id == null || username == null) {
                log.warn("Invalid user.created payload: {}", payload);
                return;
            }

            UUID userId = UUID.fromString(id);

            repo.findById(userId).orElseGet(() -> {
                log.info("Creating new user profile for {}", username);

                UserProfile profile = new UserProfile();
                profile.setId(userId);
                profile.setFirstName(username);
                profile.setLastName("");
                profile.setAddress("");
                profile.setEmail(username);
                profile.setPhoneNumber("");

                return repo.saveAndFlush(profile);
            });

        } catch (Exception e) {
            log.error("Failed to process user.created event {}", payload, e);
            throw e;
        }
    }
}
