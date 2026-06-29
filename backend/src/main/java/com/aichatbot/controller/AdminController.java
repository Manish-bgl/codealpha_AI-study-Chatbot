package com.aichatbot.controller;

import com.aichatbot.model.FaqEntry;
import com.aichatbot.service.KnowledgeBaseService;
import com.aichatbot.service.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * AdminController — REST API for admin operations.
 * 
 * Endpoints:
 *   POST   /api/admin/faq           — Add a new FAQ entry
 *   DELETE /api/admin/faq/{id}      — Delete a FAQ entry by ID
 *   POST   /api/admin/reload        — Reload knowledge base from disk
 *   GET    /api/admin/sessions      — Get session statistics
 *   DELETE /api/admin/sessions/{id} — Invalidate a specific session
 */
@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    @Autowired private KnowledgeBaseService knowledgeBaseService;
    @Autowired private SessionManager sessionManager;

    // ─── FAQ Management ────────────────────────────────────────────────────────

    /**
     * Add a new FAQ entry.
     * POST /api/admin/faq
     * Body: { "id": "DYN001", "category": "CS", "question": "...", "keywords": [...], "answer": "..." }
     */
    @PostMapping("/faq")
    public ResponseEntity<Map<String, Object>> addFaq(@RequestBody FaqEntry newFaq) {
        if (newFaq.getQuestion() == null || newFaq.getAnswer() == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "Question and Answer are required fields.");
            return ResponseEntity.badRequest().body(error);
        }
        FaqEntry created = knowledgeBaseService.addFaq(newFaq);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "FAQ entry added successfully");
        response.put("faq", created);
        response.put("totalFaqs", knowledgeBaseService.getTotalCount());
        logger.info("Admin: Added new FAQ {}", created.getId());
        return ResponseEntity.ok(response);
    }

    /**
     * Delete a FAQ entry by ID.
     * DELETE /api/admin/faq/{id}
     */
    @DeleteMapping("/faq/{id}")
    public ResponseEntity<Map<String, Object>> deleteFaq(@PathVariable String id) {
        boolean deleted = knowledgeBaseService.deleteFaq(id);
        Map<String, Object> response = new HashMap<>();
        if (deleted) {
            response.put("success", true);
            response.put("message", "FAQ entry deleted: " + id);
            response.put("totalFaqs", knowledgeBaseService.getTotalCount());
            logger.info("Admin: Deleted FAQ {}", id);
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("message", "FAQ entry not found: " + id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Reload the knowledge base from the JSON file on disk.
     * POST /api/admin/reload
     */
    @PostMapping("/reload")
    public ResponseEntity<Map<String, Object>> reloadKnowledgeBase() {
        knowledgeBaseService.reload();
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Knowledge base reloaded");
        response.put("totalFaqs", knowledgeBaseService.getTotalCount());
        response.put("categories", knowledgeBaseService.getCategories());
        logger.info("Admin: Knowledge base reloaded");
        return ResponseEntity.ok(response);
    }

    // ─── Session Management ────────────────────────────────────────────────────

    /**
     * Get session statistics.
     * GET /api/admin/sessions
     */
    @GetMapping("/sessions")
    public ResponseEntity<Map<String, Object>> getSessionStats() {
        return ResponseEntity.ok(sessionManager.getStats());
    }

    /**
     * Invalidate a session.
     * DELETE /api/admin/sessions/{sessionId}
     */
    @DeleteMapping("/sessions/{sessionId}")
    public ResponseEntity<Map<String, Object>> invalidateSession(@PathVariable String sessionId) {
        sessionManager.invalidateSession(sessionId);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Session invalidated: " + sessionId);
        return ResponseEntity.ok(response);
    }
}
