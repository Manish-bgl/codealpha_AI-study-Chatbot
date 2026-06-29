package com.aichatbot.service;

import com.aichatbot.model.FaqEntry;
import com.aichatbot.model.SessionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * ResponseGenerator — builds formatted bot responses.
 * 
 * Responsibilities:
 * - Wrap matched FAQ answers in a friendly response template
 * - Generate fallback responses when no match is found
 * - Generate greeting / help responses
 * - Include follow-up suggestions based on related topics
 */
@Service
public class ResponseGenerator {

    private static final Logger logger = LoggerFactory.getLogger(ResponseGenerator.class);

    @Autowired
    private KnowledgeBaseService knowledgeBaseService;

    // ─── Response Templates ────────────────────────────────────────────────────

    private static final List<String> GREETING_RESPONSES = List.of(
            "Hello! 👋 I'm your CS Study Assistant. What Computer Science topic would you like to explore today?",
            "Hi there! 😊 I'm ready to help you study. Ask me anything about Data Structures, Algorithms, OOP, OS, DBMS, Networks, or System Design!",
            "Hey! Great to see you. I'm here to help with your CS studies. What concept are we learning today?"
    );

    private static final List<String> FALLBACK_RESPONSES = List.of(
            "I'm sorry, I don't have a clear answer to that question yet. 🤔 Could you rephrase it or try asking about a specific CS topic like algorithms, databases, or Java?",
            "Hmm, I couldn't find a match for that query. Try asking something like 'What is a Red-Black Tree?' or 'Explain virtual memory paging'.",
            "I don't have enough information to answer that accurately. Please try rephrasing your question, or ask about other CS topics like networks, design patterns, or compilers.",
            "That's an interesting question! Unfortunately, it's outside my current CS knowledge base. Try asking about sorting algorithms, SQL injection, or the CAP theorem."
    );

    private static final List<String> THANKS_RESPONSES = List.of(
            "You're welcome! 😊 Feel free to ask more CS questions anytime.",
            "Happy to help! 🎓 Keep learning — you're doing great!",
            "Glad I could help! Ask me anything else about CS whenever you're ready."
    );

    private static final List<String> HELP_RESPONSES = List.of(
            "I can help you with:\n💻 **Data Structures & Algorithms** — Trees, Heaps, Sorting, Graph Pathfinding\n⚙️ **System Design & Distributed Systems** — Load Balancing, Sharding, CAP Theorem\n🧠 **Core CS & OOP** — Solid Principles, Design Patterns, JVM Memory\n🗄️ **DBMS & OS** — Normalization, ACID, Paging, Deadlocks\n🌐 **Networks & Web Dev** — TCP/IP, WebSockets, REST vs GraphQL\n🔒 **Security & Compilers** — SQL Injection, TLS, Abstract Syntax Trees\n\nJust type your question!",
            "Ask me questions like:\n• 'What is a segment tree?'\n• 'Explain Dijkstra\\'s algorithm under the hood'\n• 'What are SOLID principles?'\n• 'How does virtual memory paging work?'\n\nI'll do my best to explain clearly!"
    );

    private final Random random = new Random();

    // ─── Response Generation Methods ───────────────────────────────────────────

    /**
     * Build a successful match response wrapping the FAQ answer.
     */
    public String buildMatchResponse(FaqEntry faq, double confidence, SessionContext session) {
        StringBuilder response = new StringBuilder();
        response.append(faq.getAnswer());

        // Add confidence indicator for debugging (shown as category tag)
        if (confidence >= 0.7) {
            response.append("\n\n✅ *").append(faq.getCategory()).append(" — ").append(faq.getId()).append("*");
        } else if (confidence >= 0.4) {
            response.append("\n\n📖 *").append(faq.getCategory()).append("*");
        }

        return response.toString();
    }

    /**
     * Build response with related topic suggestions.
     */
    public String buildResponseWithSuggestions(FaqEntry faq, double confidence,
                                                List<FaqEntry> relatedFaqs, SessionContext session) {
        String baseResponse = buildMatchResponse(faq, confidence, session);

        if (relatedFaqs != null && !relatedFaqs.isEmpty()) {
            StringBuilder withSuggestions = new StringBuilder(baseResponse);
            withSuggestions.append("\n\n💡 **Related topics you might find useful:**");
            relatedFaqs.stream().limit(2).forEach(related -> {
                withSuggestions.append("\n• ").append(related.getQuestion());
            });
            return withSuggestions.toString();
        }
        return baseResponse;
    }

    /**
     * Generate a fallback response when no FAQ matches.
     */
    public String buildFallbackResponse(List<String> extractedKeywords) {
        String base = FALLBACK_RESPONSES.get(random.nextInt(FALLBACK_RESPONSES.size()));
        if (!extractedKeywords.isEmpty()) {
            base += "\n\n(I looked for: *" + String.join(", ", extractedKeywords) + "*)";
        }
        return base;
    }

    /**
     * Generate a greeting response.
     */
    public String buildGreetingResponse() {
        return GREETING_RESPONSES.get(random.nextInt(GREETING_RESPONSES.size()));
    }

    /**
     * Generate a help/menu response.
     */
    public String buildHelpResponse() {
        return HELP_RESPONSES.get(random.nextInt(HELP_RESPONSES.size()));
    }

    /**
     * Generate a thank-you response.
     */
    public String buildThanksResponse() {
        return THANKS_RESPONSES.get(random.nextInt(THANKS_RESPONSES.size()));
    }

    /**
     * Detect intent of a message before full NLP processing.
     * Returns one of: GREETING, THANKS, HELP, UNKNOWN
     */
    public String detectSimpleIntent(String message) {
        if (message == null) return "UNKNOWN";
        String lower = message.toLowerCase().trim();

        if (lower.matches("(hi|hello|hey|hiya|howdy|good morning|good afternoon|good evening|sup|what's up|yo).*")) {
            return "GREETING";
        }
        if (lower.matches("(thank|thanks|thank you|ty|thx|cheers|great|awesome).*")) {
            return "THANKS";
        }
        if (lower.matches("(help|menu|what can you do|topics|subjects|categories|commands).*")) {
            return "HELP";
        }
        if (lower.matches("(bye|goodbye|exit|quit|see you|cya|later).*")) {
            return "BYE";
        }
        return "QUESTION";
    }

    /**
     * Generate a goodbye response.
     */
    public String buildByeResponse() {
        return "Goodbye! 👋 Keep studying hard. All the best! 🌟";
    }
}
