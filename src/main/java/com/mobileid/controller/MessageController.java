package com.mobileid.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    @PostMapping
    public void sendMessage(@RequestBody MessageRequest req) {
        // Sauvegarde en base (à adapter selon votre logique)
        // Message savedMessage = messageService.save(req);
        // Publication temps réel via WebSocket (à implémenter avec Spring WebSocket)
    }

    public static class MessageRequest {
        private String conversationId;
        private String content;
        private String sender;
        // getters/setters
        public String getConversationId() { return conversationId; }
        public void setConversationId(String conversationId) { this.conversationId = conversationId; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public String getSender() { return sender; }
        public void setSender(String sender) { this.sender = sender; }
    }
}
