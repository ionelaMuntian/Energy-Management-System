package com.example.websocket_microservice.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.*;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void registerStompEndpoints(StompEndpointRegistry endpoints) {

        // SockJS endpoint used by the frontend:
        // SockJS("/ws")  -> proxied by Vite to ws://localhost:8086/ws
        endpoints.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")     // allow frontend dev server + Traefik
                .withSockJS()
                .setSessionCookieNeeded(false);    // prevent JSESSIONID issues
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {

        // Where clients SUBSCRIBE
        // /topic/notifications
        // /topic/chat.<userId>
        registry.enableSimpleBroker("/topic", "/queue");

        // Where clients SEND (app/chat.send)
        registry.setApplicationDestinationPrefixes("/app");
    }
}
