package com.mobileid.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

import java.util.List;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Value("${app.cors.allowed-origins:http://localhost:4200}")
    private List<String> allowedOrigins;

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // Activer le broker simple pour les topics publics et les queues utilisateur privées
        registry.enableSimpleBroker("/topic", "/user/queue");
        // Préfixe pour les destinations d'application
        registry.setApplicationDestinationPrefixes("/app");
        // Préfixe pour les destinations utilisateur (messages privés)
        registry.setUserDestinationPrefix("/user");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        String[] origins = allowedOrigins.toArray(new String[0]);

        // Endpoint WebSocket principal
        registry.addEndpoint("/ws")
                .setAllowedOrigins(origins)
                .withSockJS();

        // Endpoint WebSocket pour les notifications
        registry.addEndpoint("/ws-notifications")
                .setAllowedOrigins(origins)
                .withSockJS();
    }
}
