package com.aichatbot.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * SessionContext — maintains per-user session state including conversation history.
 * Stores up to maxHistory exchanges per session.
 */
public class SessionContext {

    private String sessionId;
    private List<ConversationTurn> history;
    private LocalDateTime createdAt;
    private LocalDateTime lastActivity;
    private String lastCategory; // last subject category discussed
    private int maxHistory;

    // ─── Inner class for a single conversation turn ────────────────────────────

    public static class ConversationTurn {
        private String userMessage;
        private String botResponse;
        private String faqId;
        private double confidence;
        private String timestamp;

        public ConversationTurn(String userMessage, String botResponse, String faqId, double confidence) {
            this.userMessage = userMessage;
            this.botResponse = botResponse;
            this.faqId = faqId;
            this.confidence = confidence;
            this.timestamp = LocalDateTime.now().toString();
        }

        public String getUserMessage() { return userMessage; }
        public String getBotResponse() { return botResponse; }
        public String getFaqId() { return faqId; }
        public double getConfidence() { return confidence; }
        public String getTimestamp() { return timestamp; }
    }

    // ─── Constructors ──────────────────────────────────────────────────────────

    public SessionContext(String sessionId, int maxHistory) {
        this.sessionId = sessionId;
        this.history = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.lastActivity = LocalDateTime.now();
        this.maxHistory = maxHistory;
    }

    // ─── Methods ──────────────────────────────────────────────────────────────

    /**
     * Adds a new conversation turn to history. Trims if exceeds maxHistory.
     */
    public void addTurn(String userMessage, String botResponse, String faqId, double confidence) {
        history.add(new ConversationTurn(userMessage, botResponse, faqId, confidence));
        if (history.size() > maxHistory) {
            history.remove(0); // remove oldest entry
        }
        this.lastActivity = LocalDateTime.now();
    }

    /**
     * Returns true if session has expired (older than timeoutMinutes).
     */
    public boolean isExpired(int timeoutMinutes) {
        return lastActivity.plusMinutes(timeoutMinutes).isBefore(LocalDateTime.now());
    }

    // ─── Getters & Setters ─────────────────────────────────────────────────────

    public String getSessionId() { return sessionId; }
    public List<ConversationTurn> getHistory() { return history; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getLastActivity() { return lastActivity; }
    public void setLastActivity(LocalDateTime lastActivity) { this.lastActivity = lastActivity; }
    public String getLastCategory() { return lastCategory; }
    public void setLastCategory(String lastCategory) { this.lastCategory = lastCategory; }
    public int getTurnCount() { return history.size(); }
}
