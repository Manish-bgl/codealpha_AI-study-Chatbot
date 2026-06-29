package com.aichatbot.model;

import java.time.LocalDateTime;
import java.util.List;

/**
 * ChatResponse — DTO for outgoing bot responses.
 * Includes the answer, confidence score, matched FAQ ID, category, and related topics.
 */
public class ChatResponse {

    private String sessionId;
    private String userMessage;
    private String botResponse;
    private double confidenceScore;      // 0.0 - 1.0
    private String matchedFaqId;
    private String matchedCategory;
    private List<String> relatedTopics;
    private boolean fallback;            // true if no good match found
    private String timestamp;
    private List<String> extractedKeywords;

    // ─── Constructors ──────────────────────────────────────────────────────────

    public ChatResponse() {
        this.timestamp = LocalDateTime.now().toString();
    }

    // ─── Builder-style setters ────────────────────────────────────────────────

    public ChatResponse sessionId(String sessionId) { this.sessionId = sessionId; return this; }
    public ChatResponse userMessage(String msg) { this.userMessage = msg; return this; }
    public ChatResponse botResponse(String response) { this.botResponse = response; return this; }
    public ChatResponse confidenceScore(double score) { this.confidenceScore = score; return this; }
    public ChatResponse matchedFaqId(String id) { this.matchedFaqId = id; return this; }
    public ChatResponse matchedCategory(String cat) { this.matchedCategory = cat; return this; }
    public ChatResponse relatedTopics(List<String> topics) { this.relatedTopics = topics; return this; }
    public ChatResponse fallback(boolean fb) { this.fallback = fb; return this; }
    public ChatResponse extractedKeywords(List<String> kw) { this.extractedKeywords = kw; return this; }

    // ─── Getters & Setters ─────────────────────────────────────────────────────

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public String getUserMessage() { return userMessage; }
    public void setUserMessage(String userMessage) { this.userMessage = userMessage; }

    public String getBotResponse() { return botResponse; }
    public void setBotResponse(String botResponse) { this.botResponse = botResponse; }

    public double getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(double confidenceScore) { this.confidenceScore = confidenceScore; }

    public String getMatchedFaqId() { return matchedFaqId; }
    public void setMatchedFaqId(String matchedFaqId) { this.matchedFaqId = matchedFaqId; }

    public String getMatchedCategory() { return matchedCategory; }
    public void setMatchedCategory(String matchedCategory) { this.matchedCategory = matchedCategory; }

    public List<String> getRelatedTopics() { return relatedTopics; }
    public void setRelatedTopics(List<String> relatedTopics) { this.relatedTopics = relatedTopics; }

    public boolean isFallback() { return fallback; }
    public void setFallback(boolean fallback) { this.fallback = fallback; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public List<String> getExtractedKeywords() { return extractedKeywords; }
    public void setExtractedKeywords(List<String> extractedKeywords) { this.extractedKeywords = extractedKeywords; }
}
