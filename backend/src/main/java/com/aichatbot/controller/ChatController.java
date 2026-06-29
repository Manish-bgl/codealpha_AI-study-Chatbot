package com.aichatbot.controller;

import com.aichatbot.model.ChatRequest;
import com.aichatbot.model.ChatResponse;
import com.aichatbot.model.FaqEntry;
import com.aichatbot.service.ChatService;
import com.aichatbot.service.KnowledgeBaseService;
import com.aichatbot.service.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ChatController — REST API controller for the main chat and FAQ endpoints.
 * 
 * Endpoints:
 *   POST /api/chat         — Send a message and get a response
 *   GET  /api/faqs         — Get all FAQ entries
 *   GET  /api/faqs/{id}    — Get a specific FAQ by ID
 *   GET  /api/categories   — Get all categories
 *   GET  /api/status       — Health/status check
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // Allow all origins for development
public class ChatController {

    private static final Logger logger = LoggerFactory.getLogger(ChatController.class);

    @Autowired private ChatService chatService;
    @Autowired private KnowledgeBaseService knowledgeBaseService;
    @Autowired private SessionManager sessionManager;

    // ─── Chat Endpoint ─────────────────────────────────────────────────────────

    /**
     * Main chat endpoint. Accepts a user message and returns bot response.
     * POST /api/chat
     * Body: { "message": "What is a linked list?", "sessionId": "optional-session-id" }
     */
    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request) {
        try {
            if (request.getMessage() == null || request.getMessage().isBlank()) {
                return ResponseEntity.badRequest().build();
            }
            ChatResponse response = chatService.processMessage(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error processing chat request: {}", e.getMessage(), e);
            ChatResponse errorResp = new ChatResponse()
                    .botResponse("Sorry, an internal error occurred. Please try again.")
                    .fallback(true);
            return ResponseEntity.internalServerError().body(errorResp);
        }
    }

    // ─── FAQ Endpoints ─────────────────────────────────────────────────────────

    /**
     * Get all FAQs, optionally filtered by category.
     * GET /api/faqs?category=CS
     */
    @GetMapping("/faqs")
    public ResponseEntity<Map<String, Object>> getAllFaqs(
            @RequestParam(required = false) String category) {
        List<FaqEntry> faqs = (category != null && !category.isBlank())
                ? knowledgeBaseService.getFaqsByCategory(category)
                : knowledgeBaseService.getAllFaqs();

        Map<String, Object> response = new HashMap<>();
        response.put("faqs", faqs);
        response.put("count", faqs.size());
        response.put("category", category != null ? category : "all");
        return ResponseEntity.ok(response);
    }

    /**
     * Get a specific FAQ by ID.
     * GET /api/faqs/{id}
     */
    @GetMapping("/faqs/{id}")
    public ResponseEntity<?> getFaqById(@PathVariable String id) {
        return knowledgeBaseService.getFaqById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get all available subject categories.
     * GET /api/categories
     */
    @GetMapping("/categories")
    public ResponseEntity<Map<String, Object>> getCategories() {
        List<String> categories = knowledgeBaseService.getCategories();
        Map<String, Object> response = new HashMap<>();
        response.put("categories", categories);
        response.put("count", categories.size());
        return ResponseEntity.ok(response);
    }

    // ─── Status Endpoint ───────────────────────────────────────────────────────

    /**
     * Status / health check endpoint.
     * GET /api/status
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("status", "running");
        status.put("service", "AI Study Chatbot");
        status.put("version", "1.0.0");
        status.put("faqCount", knowledgeBaseService.getTotalCount());
        status.put("categories", knowledgeBaseService.getCategories());
        status.put("sessions", sessionManager.getStats());
        return ResponseEntity.ok(status);
    }
}
