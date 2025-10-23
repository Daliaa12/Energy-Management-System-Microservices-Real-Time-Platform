package com.example.Chat.controller;

import com.example.Chat.model.ChatMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class ChatController {
    private final SimpMessagingTemplate simpMessageTemplate;
    private final String ADMIN_ID = "admin";

    @Autowired
    public ChatController(SimpMessagingTemplate simpMessageTemplate) {
        this.simpMessageTemplate = simpMessageTemplate;
    }

    @MessageMapping("/sendMessage")
    public void sendMessage(@Payload ChatMessage chatMessage) {
        String idSender = chatMessage.getSenderId();
        String idReciever = chatMessage.getReceiverId();
        System.out.print("Received message from ");
        System.out.print(idSender);
        System.out.print("to " + idReciever + "Message:" + chatMessage.getMessage());
        System.out.println();
        if (chatMessage.getSenderId().equals(ADMIN_ID)) {
            simpMessageTemplate.convertAndSend("/msg/" + chatMessage.getReceiverId(), chatMessage);
            System.out.println("Message sent to /msg/" + chatMessage.getReceiverId());
        } else {
            System.out.println("Message sent to /msg/admin");
            simpMessageTemplate.convertAndSend("/msg/admin", chatMessage);
        }
    }

    @MessageMapping("/typing")
    public void notifyTyping(@Payload ChatMessage chatMessage) {
        String senderId = chatMessage.getSenderId();
        String receiverId = chatMessage.getReceiverId();
        System.out.println("Typing notification from: " + senderId + " to: " + receiverId);

        if (senderId.equals(ADMIN_ID)) {
            String topic = "/notify/typing/" + receiverId;
            System.out.println("Sending typing notification to: " + topic);
            simpMessageTemplate.convertAndSend(topic, chatMessage);
        } else {
            String topic = "/notify/admin/typing";
            System.out.println("Sending typing notification to admin at: " + topic);
            simpMessageTemplate.convertAndSend(topic, chatMessage);
        }
    }

    @MessageMapping("/read")
    public void notifyRead(@Payload ChatMessage chatMessage) {
        if (chatMessage.getSenderId().equals(ADMIN_ID)) {
            simpMessageTemplate.convertAndSend("/notify/read/"+ chatMessage.getReceiverId(), chatMessage);
        } else {
            simpMessageTemplate.convertAndSend("/notify/admin/read", chatMessage);
        }
    }
}