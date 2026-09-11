package com.expensetracker.ai;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a single message exchange in the AI Advisor chat.
 */
public class AIChatMessage {
    private final String sender; // "user" or "assistant"
    private final String content;
    private final LocalDateTime timestamp;
    private final List<String> suggestionChips;

    public AIChatMessage(String sender, String content) {
        this(sender, content, new ArrayList<>());
    }

    public AIChatMessage(String sender, String content, List<String> suggestionChips) {
        this.sender = sender;
        this.content = content;
        this.timestamp = LocalDateTime.now();
        this.suggestionChips = suggestionChips != null ? suggestionChips : new ArrayList<>();
    }

    public String getSender() {
        return sender;
    }

    public boolean isUser() {
        return "user".equalsIgnoreCase(sender);
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public List<String> getSuggestionChips() {
        return suggestionChips;
    }
}
