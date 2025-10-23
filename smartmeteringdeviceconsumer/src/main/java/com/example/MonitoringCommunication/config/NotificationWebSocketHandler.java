package com.example.MonitoringCommunication.config;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Component
public class NotificationWebSocketHandler {

    private final SimpMessagingTemplate messagingTemplate;

    public NotificationWebSocketHandler(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void sendMessageToClients(String message) {
        String jsonMessage = "{\"message\": \"" + message + "\"}";
        messagingTemplate.convertAndSend("/topic/notifications", jsonMessage);
    }
    public void sendMessageToClient(String clientId, String message) {
        String jsonMessage = "{\"message\": \"" + message + "\"}";
        messagingTemplate.convertAndSendToUser(clientId, "/topic/notifications", jsonMessage);
    }

}
