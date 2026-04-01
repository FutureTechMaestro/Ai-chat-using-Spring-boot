package com.example.springai.model;

import java.time.LocalDateTime;

public class ChatResponse {

    private Long id;
    private String reply;
    private LocalDateTime createdAt;

    public ChatResponse(Long id, String reply, LocalDateTime createdAt) {
        this.id = id;
        this.reply = reply;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getReply() {
        return reply;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
