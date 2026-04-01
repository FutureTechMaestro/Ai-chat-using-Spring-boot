package com.example.springai.model;

import java.time.LocalDateTime;

public class ChatHistoryItem {

    private final Long id;
    private final String userMessage;
    private final String aiResponse;
    private final LocalDateTime createdAt;

    public ChatHistoryItem(Long id, String userMessage, String aiResponse, LocalDateTime createdAt) {
        this.id = id;
        this.userMessage = userMessage;
        this.aiResponse = aiResponse;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getUserMessage() {
        return userMessage;
    }

    public String getAiResponse() {
        return aiResponse;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
