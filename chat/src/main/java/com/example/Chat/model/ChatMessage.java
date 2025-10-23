package com.example.Chat.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class ChatMessage {
    private String message;
    private String senderId;
    private String receiverId;
    private String timestamp;
    private Boolean typing;
    private Boolean seen;

}