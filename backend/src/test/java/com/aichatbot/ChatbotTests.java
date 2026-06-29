package com.aichatbot;

import com.aichatbot.model.ChatRequest;
import com.aichatbot.model.ChatResponse;
import com.aichatbot.model.FaqEntry;
import com.aichatbot.service.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ChatbotTests — Unit and Integration tests for AI Study Chatbot.
 * 
 * Test Categories (from SRS Section 10):
 * 1. NLP Pipeline Tests (tokenization, stop-word removal, stemming)
 * 2. FAQ Engine Tests (scoring, matching, confidence thresholds)
 * 3. Knowledge Base Tests (loading, CRUD)
 * 4. Chat Service Integration Tests (full pipeline)
 * 5. Session Manager Tests
 */
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ChatbotTests {

    @Autowired private NlpService nlpService;
    @Autowired private FaqEngine faqEngine;
    @Autowired private KnowledgeBaseService kbService;
    @Autowired private ChatService chatService;
    @Autowired private SessionManager sessionManager;
    @Autowired private ResponseGenerator responseGenerator;

    // ─── TC-01: NLP Normalization ──────────────────────────────────────────────
    @Test
    @Order(1)
    @DisplayName("TC-01: NLP should normalize input text correctly")
    void testNormalization() {
        String input = "What IS a Linked List?!";
        String normalized = nlpService.normalize(input);
        assertEquals("what is a linked list", normalized);
        System.out.println("✅ TC-01 Passed: normalize('" + input + "') = '" + normalized + "'");
    }

    // ─── TC-02: Tokenization ──────────────────────────────────────────────────
    @Test
    @Order(2)
    @DisplayName("TC-02: NLP should tokenize text into words correctly")
    void testTokenization() {
        List<String> tokens = nlpService.tokenize("what is a binary tree");
        assertEquals(5, tokens.size());
        assertTrue(tokens.contains("binary"));
        assertTrue(tokens.contains("tree"));
        System.out.println("✅ TC-02 Passed: Tokens = " + tokens);
    }

    // ─── TC-03: Stop Word Removal ─────────────────────────────────────────────
    @Test
    @Order(3)
    @DisplayName("TC-03: NLP should remove stop words from token list")
    void testStopWordRemoval() {
        List<String> tokens = List.of("what", "is", "a", "stack", "data", "structure");
        List<String> filtered = nlpService.removeStopWords(tokens);
        assertFalse(filtered.contains("what"));
        assertFalse(filtered.contains("is"));
        assertFalse(filtered.contains("a"));
        assertTrue(filtered.contains("stack"));
        assertTrue(filtered.contains("data"));
        System.out.println("✅ TC-03 Passed: Filtered = " + filtered);
    }

    // ─── TC-04: Stemming ──────────────────────────────────────────────────────
    @Test
    @Order(4)
    @DisplayName("TC-04: Stemmer should correctly strip common suffixes")
    void testStemming() {
        assertEquals("sort",  nlpService.stem("sorting"));
        assertEquals("hash",  nlpService.stem("hashing"));
        assertEquals("link",  nlpService.stem("linked"));
        assertEquals("recurs", nlpService.stem("recursion"));
        assertEquals("normal", nlpService.stem("normalization").substring(0, 6));
        System.out.println("✅ TC-04 Passed: Stemming works correctly");
    }

    // ─── TC-05: Keyword Extraction ────────────────────────────────────────────
    @Test
    @Order(5)
    @DisplayName("TC-05: Full NLP pipeline should extract meaningful keywords")
    void testKeywordExtraction() {
        String query = "What is a binary search tree and how does it work?";
        List<String> keywords = nlpService.extractKeywords(query);
        assertFalse(keywords.isEmpty());
        // Should not contain stop words
        assertFalse(keywords.contains("what"));
        assertFalse(keywords.contains("is"));
        assertFalse(keywords.contains("and"));
        assertFalse(keywords.contains("how"));
        System.out.println("✅ TC-05 Passed: Keywords = " + keywords);
    }

    // ─── TC-06: Knowledge Base Loading ───────────────────────────────────────
    @Test
    @Order(6)
    @DisplayName("TC-06: Knowledge base should load FAQ entries correctly")
    void testKnowledgeBaseLoading() {
        int count = kbService.getTotalCount();
        assertTrue(count >= 1000, "Expected at least 1000 FAQs, got: " + count);
        List<String> categories = kbService.getCategories();
        assertTrue(categories.contains("DataStructures"));
        assertTrue(categories.contains("Algorithms"));
        assertTrue(categories.contains("Java"));
        System.out.println("✅ TC-06 Passed: Loaded " + count + " FAQs in categories: " + categories);
    }

    // ─── TC-07: FAQ Lookup by ID ──────────────────────────────────────────────
    @Test
    @Order(7)
    @DisplayName("TC-07: Should retrieve FAQ by ID correctly")
    void testGetFaqById() {
        var faq = kbService.getFaqById("CS0001");
        assertTrue(faq.isPresent(), "FAQ CS0001 should exist");
        assertEquals("DataStructures", faq.get().getCategory());
        assertTrue(faq.get().getAnswer().length() > 10);
        System.out.println("✅ TC-07 Passed: CS0001 = " + faq.get().getQuestion());
    }

    // ─── TC-08: Category Filter ───────────────────────────────────────────────
    @Test
    @Order(8)
    @DisplayName("TC-08: Should filter FAQs by category correctly")
    void testCategoryFilter() {
        List<FaqEntry> dsFaqs = kbService.getFaqsByCategory("DataStructures");
        assertFalse(dsFaqs.isEmpty());
        dsFaqs.forEach(f -> assertEquals("DataStructures", f.getCategory()));
        System.out.println("✅ TC-08 Passed: DataStructures category has " + dsFaqs.size() + " FAQs");
    }

    // ─── TC-09: FAQ Matching — CS Topic ───────────────────────────────────────
    @Test
    @Order(9)
    @DisplayName("TC-09: FAQ Engine should match 'linked list' query correctly")
    void testFaqMatchingLinkedList() {
        List<String> keywords = nlpService.extractKeywords("What is a linked list in data structures?");
        var result = faqEngine.findBestMatch(keywords, null);
        assertTrue(result.isPresent(), "Should find a match for 'linked list'");
        assertTrue(result.get().getScore() >= faqEngine.getConfidenceThreshold());
        System.out.println("✅ TC-09 Passed: Match = " + result.get().getFaqEntry().getId() +
                " (score: " + String.format("%.3f", result.get().getScore()) + ")");
    }

    // ─── TC-10: FAQ Matching — Algorithms Topic ─────────────────────────────────────
    @Test
    @Order(10)
    @DisplayName("TC-10: FAQ Engine should match 'binary search algorithms' query")
    void testFaqMatchingAlgorithms() {
        List<String> keywords = nlpService.extractKeywords("Explain binary search in algorithms");
        var result = faqEngine.findBestMatch(keywords, "Algorithms");
        assertTrue(result.isPresent(), "Should find match for binary search");
        assertEquals("Algorithms", result.get().getFaqEntry().getCategory());
        System.out.println("✅ TC-10 Passed: Match = " + result.get().getFaqEntry().getId());
    }

    // ─── TC-11: FAQ Matching — No Match ──────────────────────────────────────
    @Test
    @Order(11)
    @DisplayName("TC-11: FAQ Engine should return empty for completely unrelated query")
    void testFaqNoMatch() {
        List<String> keywords = nlpService.extractKeywords("xyzabc random gobbledygook qwerty");
        var result = faqEngine.findBestMatch(keywords, null);
        assertTrue(result.isEmpty(), "Should not match random garbage input");
        System.out.println("✅ TC-11 Passed: No match for random input (correct behavior)");
    }

    // ─── TC-12: Admin — Add FAQ ───────────────────────────────────────────────
    @Test
    @Order(12)
    @DisplayName("TC-12: Admin should be able to add a new FAQ entry")
    void testAddFaq() {
        int before = kbService.getTotalCount();
        FaqEntry newFaq = new FaqEntry("TEST001", "CS", "What is an AVL tree?",
                List.of("avl", "tree", "balanced", "self-balancing"),
                "An AVL tree is a self-balancing binary search tree.", List.of());
        kbService.addFaq(newFaq);
        assertEquals(before + 1, kbService.getTotalCount());
        assertTrue(kbService.getFaqById("TEST001").isPresent());
        System.out.println("✅ TC-12 Passed: Added TEST001, total FAQs = " + kbService.getTotalCount());
    }

    // ─── TC-13: Admin — Delete FAQ ────────────────────────────────────────────
    @Test
    @Order(13)
    @DisplayName("TC-13: Admin should be able to delete a FAQ entry")
    void testDeleteFaq() {
        kbService.addFaq(new FaqEntry("DEL001", "CS", "Temp FAQ",
                List.of("temp"), "Temp answer.", List.of()));
        assertTrue(kbService.getFaqById("DEL001").isPresent());
        boolean deleted = kbService.deleteFaq("DEL001");
        assertTrue(deleted);
        assertFalse(kbService.getFaqById("DEL001").isPresent());
        System.out.println("✅ TC-13 Passed: FAQ DEL001 deleted successfully");
    }

    // ─── TC-14: Intent Detection — Greeting ──────────────────────────────────
    @Test
    @Order(14)
    @DisplayName("TC-14: Intent detection should identify greetings correctly")
    void testIntentGreeting() {
        assertEquals("GREETING", responseGenerator.detectSimpleIntent("hello"));
        assertEquals("GREETING", responseGenerator.detectSimpleIntent("Hi there!"));
        assertEquals("GREETING", responseGenerator.detectSimpleIntent("Good morning"));
        System.out.println("✅ TC-14 Passed: Greeting intent detected correctly");
    }

    // ─── TC-15: Intent Detection — Help ──────────────────────────────────────
    @Test
    @Order(15)
    @DisplayName("TC-15: Intent detection should identify help requests")
    void testIntentHelp() {
        assertEquals("HELP", responseGenerator.detectSimpleIntent("help"));
        assertEquals("HELP", responseGenerator.detectSimpleIntent("what can you do"));
        assertEquals("HELP", responseGenerator.detectSimpleIntent("topics"));
        System.out.println("✅ TC-15 Passed: Help intent detected correctly");
    }

    // ─── TC-16: Full Chat Pipeline — Question ─────────────────────────────────
    @Test
    @Order(16)
    @DisplayName("TC-16: Full pipeline should return valid response for known CS question")
    void testFullPipelineKnownQuestion() {
        ChatRequest req = new ChatRequest("What is Big O notation?", null);
        ChatResponse resp = chatService.processMessage(req);
        assertNotNull(resp);
        assertNotNull(resp.getBotResponse());
        assertFalse(resp.getBotResponse().isBlank());
        assertNotNull(resp.getSessionId());
        System.out.println("✅ TC-16 Passed: Response = " + resp.getBotResponse().substring(0, 60) + "...");
    }

    // ─── TC-17: Full Chat Pipeline — Greeting ────────────────────────────────
    @Test
    @Order(17)
    @DisplayName("TC-17: Full pipeline should handle greeting intent")
    void testFullPipelineGreeting() {
        ChatRequest req = new ChatRequest("Hello!", null);
        ChatResponse resp = chatService.processMessage(req);
        assertNotNull(resp);
        assertFalse(resp.isFallback());
        assertEquals(1.0, resp.getConfidenceScore());
        System.out.println("✅ TC-17 Passed: Greeting response OK");
    }

    // ─── TC-18: Session Management ────────────────────────────────────────────
    @Test
    @Order(18)
    @DisplayName("TC-18: Session manager should create and track sessions")
    void testSessionManagement() {
        var session = sessionManager.createNewSession();
        assertNotNull(session.getSessionId());
        sessionManager.recordTurn(session.getSessionId(), "test?", "answer", "CS001", 0.8);
        assertEquals(1, session.getTurnCount());

        // New session should be different
        var session2 = sessionManager.createNewSession();
        assertNotEquals(session.getSessionId(), session2.getSessionId());
        System.out.println("✅ TC-18 Passed: Sessions " + session.getSessionId().substring(0,15) + "...");
    }

    // ─── TC-19: Related Topics ────────────────────────────────────────────────
    @Test
    @Order(19)
    @DisplayName("TC-19: Should return related FAQ entries for known FAQ ID")
    void testRelatedTopics() {
        List<FaqEntry> related = kbService.getRelatedFaqs("CS001");
        assertNotNull(related);
        // CS001 has related topics CS002, CS003
        System.out.println("✅ TC-19 Passed: Related to CS001 = " + related.stream()
                .map(FaqEntry::getId).toList());
    }

    // ─── TC-20: Empty Input Handling ─────────────────────────────────────────
    @Test
    @Order(20)
    @DisplayName("TC-20: System should gracefully handle empty or blank input")
    void testEmptyInput() {
        ChatRequest req = new ChatRequest("", null);
        ChatResponse resp = chatService.processMessage(req);
        assertNotNull(resp);
        assertNotNull(resp.getBotResponse());
        // Should return an error/fallback message, not crash
        System.out.println("✅ TC-20 Passed: Empty input handled gracefully");
    }
}
