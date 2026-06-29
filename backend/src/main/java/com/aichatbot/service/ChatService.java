package com.aichatbot.service;

import com.aichatbot.model.ChatRequest;
import com.aichatbot.model.ChatResponse;
import com.aichatbot.model.FaqEntry;
import com.aichatbot.model.SessionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * ChatService — Main orchestrator of the chatbot pipeline.
 * 
 * Conversation flow:
 *   1. Detect simple intent (greeting, thanks, help, bye)
 *   2. Extract keywords via NLP pipeline
 *   3. Run FAQ engine to find best match
 *   4. Generate response (match or fallback)
 *   5. Record turn in session history
 *   6. Return ChatResponse with all metadata
 */
@Service
public class ChatService {

    private static final Logger logger = LoggerFactory.getLogger(ChatService.class);

    @Autowired private NlpService nlpService;
    @Autowired private FaqEngine faqEngine;
    @Autowired private KnowledgeBaseService knowledgeBaseService;
    @Autowired private ResponseGenerator responseGenerator;
    @Autowired private SessionManager sessionManager;

    // ─── Main Chat Processing ──────────────────────────────────────────────────

    /**
     * Process a chat request and return a full ChatResponse.
     * This is the main entry point called by ChatController.
     */
    public ChatResponse processMessage(ChatRequest request) {
        logger.info("Processing message from session [{}]: '{}'",
                request.getSessionId(), request.getMessage());

        // Get or create session
        SessionContext session = sessionManager.getOrCreateSession(request.getSessionId());
        String sessionId = session.getSessionId();

        // Input validation
        if (request.getMessage() == null || request.getMessage().isBlank()) {
            return buildErrorResponse(sessionId, "Please type a message.");
        }

        String userMessage = request.getMessage().trim();

        // Stage 1: Detect simple intent (before full NLP)
        String intent = responseGenerator.detectSimpleIntent(userMessage);
        logger.debug("Detected intent: {} for message: '{}'", intent, userMessage);

        switch (intent) {
            case "GREETING":
                String greetingResp = responseGenerator.buildGreetingResponse();
                sessionManager.recordTurn(sessionId, userMessage, greetingResp, "GREETING", 1.0);
                return buildSimpleResponse(sessionId, userMessage, greetingResp, 1.0, false);

            case "THANKS":
                String thanksResp = responseGenerator.buildThanksResponse();
                sessionManager.recordTurn(sessionId, userMessage, thanksResp, "THANKS", 1.0);
                return buildSimpleResponse(sessionId, userMessage, thanksResp, 1.0, false);

            case "HELP":
                String helpResp = responseGenerator.buildHelpResponse();
                sessionManager.recordTurn(sessionId, userMessage, helpResp, "HELP", 1.0);
                return buildSimpleResponse(sessionId, userMessage, helpResp, 1.0, false);

            case "BYE":
                String byeResp = responseGenerator.buildByeResponse();
                sessionManager.recordTurn(sessionId, userMessage, byeResp, "BYE", 1.0);
                return buildSimpleResponse(sessionId, userMessage, byeResp, 1.0, false);
        }

        // Stage 2: NLP Pipeline — extract keywords
        List<String> keywords = nlpService.extractKeywords(userMessage);
        logger.debug("Extracted keywords: {}", keywords);

        if (keywords.isEmpty()) {
            String fallback = "I couldn't extract meaningful keywords from your message. " +
                    "Please ask a clear question like 'What is a stack?' or 'Explain OOP'.";
            sessionManager.recordTurn(sessionId, userMessage, fallback, null, 0.0);
            return buildFallbackResponse(sessionId, userMessage, fallback, keywords);
        }

        // Stage 3: FAQ Engine — find best match
        Optional<FaqEngine.MatchResult> matchResult = faqEngine.findBestMatch(
                keywords, request.getCategory());

        // Stage 4: Build response
        if (matchResult.isPresent()) {
            FaqEngine.MatchResult match = matchResult.get();
            FaqEntry faq = match.getFaqEntry();

            // Get related FAQs for suggestions
            List<FaqEntry> relatedFaqs = knowledgeBaseService.getRelatedFaqs(faq.getId());

            // Build response with suggestions
            String responseText = responseGenerator.buildResponseWithSuggestions(
                    faq, match.getScore(), relatedFaqs, session);

            // Record in session
            sessionManager.recordTurn(sessionId, userMessage, responseText, faq.getId(), match.getScore());
            sessionManager.updateCategory(sessionId, faq.getCategory());

            logger.info("Matched FAQ [{}] with score {:.3f}", faq.getId(), match.getScore());

            // Build full response
            return new ChatResponse()
                    .sessionId(sessionId)
                    .userMessage(userMessage)
                    .botResponse(responseText)
                    .confidenceScore(Math.round(match.getScore() * 1000.0) / 1000.0)
                    .matchedFaqId(faq.getId())
                    .matchedCategory(faq.getCategory())
                    .relatedTopics(faq.getRelatedTopics())
                    .extractedKeywords(keywords)
                    .fallback(false);

        } else {
            // Stage 5: Fallback response
            String fallbackText = responseGenerator.buildFallbackResponse(keywords);
            sessionManager.recordTurn(sessionId, userMessage, fallbackText, null, 0.0);

            logger.info("No FAQ match found for keywords: {}", keywords);
            return buildFallbackResponse(sessionId, userMessage, fallbackText, keywords);
        }
    }

    // ─── Helper Methods ────────────────────────────────────────────────────────

    private ChatResponse buildSimpleResponse(String sessionId, String userMsg,
                                              String botResp, double confidence, boolean isFallback) {
        return new ChatResponse()
                .sessionId(sessionId)
                .userMessage(userMsg)
                .botResponse(botResp)
                .confidenceScore(confidence)
                .fallback(isFallback);
    }

    private ChatResponse buildFallbackResponse(String sessionId, String userMsg,
                                                String botResp, List<String> keywords) {
        return new ChatResponse()
                .sessionId(sessionId)
                .userMessage(userMsg)
                .botResponse(botResp)
                .confidenceScore(0.0)
                .extractedKeywords(keywords)
                .fallback(true);
    }

    private ChatResponse buildErrorResponse(String sessionId, String errorMsg) {
        return new ChatResponse()
                .sessionId(sessionId)
                .botResponse(errorMsg)
                .confidenceScore(0.0)
                .fallback(true);
    }
}
