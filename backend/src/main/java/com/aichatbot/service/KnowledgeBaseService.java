package com.aichatbot.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.aichatbot.model.FaqEntry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

/**
 * KnowledgeBaseService — Loads and manages the FAQ knowledge base from JSON.
 * Supports CRUD operations, category filtering, and knowledge base reload.
 */
@Service
public class KnowledgeBaseService {

    private static final Logger logger = LoggerFactory.getLogger(KnowledgeBaseService.class);

    @Value("${chatbot.knowledge-base.path}")
    private Resource knowledgeBaseResource;

    private List<FaqEntry> faqs = new ArrayList<>();
    private Map<String, FaqEntry> faqById = new HashMap<>();
    private Map<String, List<FaqEntry>> faqByCategory = new HashMap<>();

    // ─── Initialization ────────────────────────────────────────────────────────

    @PostConstruct
    public void loadKnowledgeBase() {
        try (InputStream is = knowledgeBaseResource.getInputStream()) {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(is);
            JsonNode faqsNode = root.get("faqs");

            faqs.clear();
            faqById.clear();
            faqByCategory.clear();

            if (faqsNode != null && faqsNode.isArray()) {
                for (JsonNode node : faqsNode) {
                    FaqEntry entry = new FaqEntry();
                    entry.setId(node.get("id").asText());
                    entry.setCategory(node.get("category").asText());
                    entry.setQuestion(node.get("question").asText());
                    entry.setAnswer(node.get("answer").asText());

                    List<String> keywords = new ArrayList<>();
                    node.get("keywords").forEach(k -> keywords.add(k.asText().toLowerCase()));
                    entry.setKeywords(keywords);

                    List<String> related = new ArrayList<>();
                    if (node.has("relatedTopics")) {
                        node.get("relatedTopics").forEach(r -> related.add(r.asText()));
                    }
                    entry.setRelatedTopics(related);

                    faqs.add(entry);
                    faqById.put(entry.getId(), entry);
                    faqByCategory.computeIfAbsent(entry.getCategory(), k -> new ArrayList<>()).add(entry);
                }
            }
            logger.info("Knowledge base loaded: {} FAQ entries across {} categories",
                    faqs.size(), faqByCategory.size());
        } catch (Exception e) {
            logger.error("Failed to load knowledge base: {}", e.getMessage(), e);
        }
    }

    // ─── Query Methods ─────────────────────────────────────────────────────────

    /**
     * Get all FAQ entries.
     */
    public List<FaqEntry> getAllFaqs() {
        return Collections.unmodifiableList(faqs);
    }

    /**
     * Get FAQ entry by ID.
     */
    public Optional<FaqEntry> getFaqById(String id) {
        return Optional.ofNullable(faqById.get(id));
    }

    /**
     * Get all FAQs in a specific category.
     */
    public List<FaqEntry> getFaqsByCategory(String category) {
        return faqByCategory.getOrDefault(category, Collections.emptyList());
    }

    /**
     * Get all available categories.
     */
    public List<String> getCategories() {
        return new ArrayList<>(faqByCategory.keySet());
    }

    /**
     * Get FAQs related to a given FAQ ID.
     */
    public List<FaqEntry> getRelatedFaqs(String faqId) {
        FaqEntry entry = faqById.get(faqId);
        if (entry == null || entry.getRelatedTopics() == null) return Collections.emptyList();
        return entry.getRelatedTopics().stream()
                .map(faqById::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    // ─── CRUD Operations ───────────────────────────────────────────────────────

    /**
     * Add a new FAQ entry dynamically (Admin module).
     */
    public FaqEntry addFaq(FaqEntry newFaq) {
        if (newFaq.getId() == null || newFaq.getId().isBlank()) {
            newFaq.setId("DYN" + (faqs.size() + 1));
        }
        faqs.add(newFaq);
        faqById.put(newFaq.getId(), newFaq);
        faqByCategory.computeIfAbsent(newFaq.getCategory(), k -> new ArrayList<>()).add(newFaq);
        logger.info("Added new FAQ: {}", newFaq.getId());
        return newFaq;
    }

    /**
     * Delete a FAQ entry by ID (Admin module).
     */
    public boolean deleteFaq(String id) {
        FaqEntry entry = faqById.remove(id);
        if (entry != null) {
            faqs.remove(entry);
            List<FaqEntry> catList = faqByCategory.get(entry.getCategory());
            if (catList != null) catList.remove(entry);
            logger.info("Deleted FAQ: {}", id);
            return true;
        }
        return false;
    }

    /**
     * Get total count of FAQs.
     */
    public int getTotalCount() { return faqs.size(); }

    /**
     * Reload the knowledge base from disk (useful after external updates).
     */
    public void reload() {
        logger.info("Reloading knowledge base...");
        loadKnowledgeBase();
    }
}
