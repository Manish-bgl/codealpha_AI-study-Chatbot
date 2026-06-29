package com.aichatbot.model;

/**
 * ChatRequest — DTO (Data Transfer Object) for incoming chat messages.
 * Sent by the frontend as a JSON POST body to /api/chat.
 */
public class ChatRequest {

    private String message;
    private String sessionId;
    private String category; // optional: filter by subject category

    // ─── Constructors ──────────────────────────────────────────────────────────

    public ChatRequest() {}

    public ChatRequest(String message, String sessionId) {
        this.message = message;
        this.sessionId = sessionId;
    }

    // ─── Getters & Setters ─────────────────────────────────────────────────────

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    @Override
    public String toString() {
        return "ChatRequest{sessionId='" + sessionId + "', message='" + message + "'}";
    }
}
