package com.aichatbot.service;

import com.aichatbot.model.SessionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * SessionManager — manages per-user chat sessions.
 * 
 * Features:
 * - Session creation with unique IDs
 * - Session history tracking (bounded to maxHistory)
 * - Automatic session expiry cleanup (scheduled every 10 minutes)
 * - Thread-safe using ConcurrentHashMap
 */
@Service
public class SessionManager {

    private static final Logger logger = LoggerFactory.getLogger(SessionManager.class);

    @Value("${chatbot.session.timeout:30}")
    private int sessionTimeoutMinutes;

    @Value("${chatbot.session.max-history:50}")
    private int maxHistory;

    // Thread-safe session store: sessionId → SessionContext
    private final Map<String, SessionContext> sessions = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        logger.info("SessionManager initialized (timeout={}min, maxHistory={})", 
                sessionTimeoutMinutes, maxHistory);
    }

    // ─── Session Lifecycle ─────────────────────────────────────────────────────

    /**
     * Get an existing session or create a new one.
     * 
     * @param sessionId The session ID from the client (or null to create a new one)
     * @return The SessionContext
     */
    public SessionContext getOrCreateSession(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return createNewSession();
        }
        SessionContext session = sessions.get(sessionId);
        if (session == null || session.isExpired(sessionTimeoutMinutes)) {
            logger.debug("Session {} not found or expired, creating new session", sessionId);
            session = createNewSession();
            sessions.put(session.getSessionId(), session);
        }
        return session;
    }

    /**
     * Create a new session with a unique ID.
     */
    public SessionContext createNewSession() {
        String newId = UUID.randomUUID().toString();
        SessionContext session = new SessionContext(newId, maxHistory);
        sessions.put(newId, session);
        logger.debug("Created new session: {}", newId);
        return session;
    }

    /**
     * Record a conversation turn in a session.
     */
    public void recordTurn(String sessionId, String userMsg, String botResponse,
                           String faqId, double confidence) {
        SessionContext session = sessions.get(sessionId);
        if (session != null) {
            session.addTurn(userMsg, botResponse, faqId, confidence);
        }
    }

    /**
     * Update the last category discussed in a session.
     */
    public void updateCategory(String sessionId, String category) {
        SessionContext session = sessions.get(sessionId);
        if (session != null) {
            session.setLastCategory(category);
        }
    }

    /**
     * Invalidate/destroy a session.
     */
    public void invalidateSession(String sessionId) {
        sessions.remove(sessionId);
        logger.debug("Session invalidated: {}", sessionId);
    }

    /**
     * Get statistics about current sessions.
     */
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("activeSessions", sessions.size());
        stats.put("totalTurns", sessions.values().stream().mapToInt(SessionContext::getTurnCount).sum());
        return stats;
    }

    // ─── Scheduled Cleanup ─────────────────────────────────────────────────────

    /**
     * Automatically remove expired sessions every 10 minutes.
     * Prevents memory leaks in long-running deployments.
     */
    @Scheduled(fixedDelay = 600000) // every 10 minutes
    public void cleanupExpiredSessions() {
        int before = sessions.size();
        sessions.entrySet().removeIf(entry -> entry.getValue().isExpired(sessionTimeoutMinutes));
        int removed = before - sessions.size();
        if (removed > 0) {
            logger.info("Cleaned up {} expired sessions. Active sessions: {}", removed, sessions.size());
        }
    }
}
