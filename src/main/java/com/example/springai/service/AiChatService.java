package com.example.springai.service;

import com.example.springai.entity.ChatMessageEntity;
import com.example.springai.model.ChatHistoryItem;
import com.example.springai.model.ChatResponse;
import com.example.springai.repository.ChatMessageRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AiChatService {

    private final ChatClient chatClient;
    private final ChatMessageRepository chatMessageRepository;

    public AiChatService(ChatClient.Builder chatClientBuilder, ChatMessageRepository chatMessageRepository) {
        this.chatClient = chatClientBuilder.build();
        this.chatMessageRepository = chatMessageRepository;
    }

    @Transactional
    public ChatResponse ask(String userMessage) {
        String normalized = userMessage == null ? "" : userMessage.trim();
        if (normalized.isBlank()) {
            throw new IllegalArgumentException("message is required");
        }

        String reply = null;
        String failureReason = null;
        try {
            reply = chatClient.prompt()
                    .system("You are a helpful backend assistant. Always provide a direct and clear response.")
                    .user(normalized)
                    .call()
                    .content();
        } catch (Exception ex) {
            failureReason = formatAiError(ex);
        }

        if (reply == null || reply.trim().isBlank()) {
            reply = buildFallbackReply(normalized, failureReason);
        }

        ChatMessageEntity saved = new ChatMessageEntity();
        saved.setUserMessage(normalized);
        saved.setAiResponse(reply);
        saved.setCreatedAt(LocalDateTime.now());
        ChatMessageEntity persisted = chatMessageRepository.save(saved);

        return new ChatResponse(persisted.getId(), persisted.getAiResponse(), persisted.getCreatedAt());
    }

    private String formatAiError(Exception ex) {
        String raw = ex.getMessage() == null ? "" : ex.getMessage();
        String lower = raw.toLowerCase();

        if (lower.contains("401") || lower.contains("invalid api key")) {
            return "Model authentication failed. Verify provider credentials.";
        }
        if (lower.contains("429") || lower.contains("quota")) {
            return "Model quota/rate limit reached.";
        }
        if (lower.contains("model")) {
            return "Model access failed. Check the configured model in application.yml.";
        }
        if (raw.isBlank()) {
            return "AI request failed due to an unknown backend error.";
        }
        return "AI request failed: " + raw;
    }

    private String buildFallbackReply(String message, String failureReason) {
        if (isGreeting(message)) {
            return "Hi. I am ready. Ask me anything and I will help.";
        }

        if (failureReason == null || failureReason.isBlank()) {
            return "I received your message: \"" + message + "\". I cannot generate a model response right now, but I am still online.";
        }

        return "I received your message: \"" + message + "\". I cannot reach the AI model right now. Reason: "
                + failureReason;
    }

    private boolean isGreeting(String text) {
        String t = text.toLowerCase();
        return t.equals("hi") || t.equals("hello") || t.equals("hey");
    }

    @Transactional(readOnly = true)
    public List<ChatHistoryItem> history() {
        return chatMessageRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(entity -> new ChatHistoryItem(
                        entity.getId(),
                        entity.getUserMessage(),
                        entity.getAiResponse(),
                        entity.getCreatedAt()))
                .toList();
    }

    @Transactional
    public void deleteHistoryItem(Long id) {
        if (!chatMessageRepository.existsById(id)) {
            throw new IllegalArgumentException("History item not found for id: " + id);
        }
        chatMessageRepository.deleteById(id);
    }

    @Transactional
    public void clearHistory() {
        chatMessageRepository.deleteAll();
    }

}
