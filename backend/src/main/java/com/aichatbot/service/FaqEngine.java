package com.aichatbot.service;

import com.aichatbot.model.FaqEntry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * FaqEngine — Core matching engine that scores FAQ entries against user query keywords.
 * 
 * Scoring Formula (from SRS Section 5):
 *   score = (keywordOverlap / totalFaqKeywords) * 0.6
 *         + (keywordOverlap / queryKeywords)   * 0.4
 * 
 * This gives a weighted blend of:
 *   - Recall:    how many FAQ keywords are in the query (0.6 weight)
 *   - Precision: how many query keywords matched the FAQ (0.4 weight)
 */
@Service
public class FaqEngine {

    private static final Logger logger = LoggerFactory.getLogger(FaqEngine.class);

    @Value("${chatbot.confidence.threshold:0.25}")
    private double confidenceThreshold;

    @Autowired
    private KnowledgeBaseService knowledgeBaseService;

    @Autowired
    private NlpService nlpService;

    // ─── Inner Result Class ────────────────────────────────────────────────────

    public static class MatchResult {
        private final FaqEntry faqEntry;
        private final double score;
        private final int overlapCount;

        public MatchResult(FaqEntry faqEntry, double score, int overlapCount) {
            this.faqEntry = faqEntry;
            this.score = score;
            this.overlapCount = overlapCount;
        }

        public FaqEntry getFaqEntry() { return faqEntry; }
        public double getScore() { return score; }
        public int getOverlapCount() { return overlapCount; }
    }

    // ─── Main Matching Methods ─────────────────────────────────────────────────

    /**
     * Find the best matching FAQ entry for a given list of query keywords.
     * Optionally restricted to a specific category.
     * 
     * @param queryKeywords  Extracted keywords from user's query (NLP-processed)
     * @param categoryFilter Optional category filter (null = search all)
     * @return Optional MatchResult (empty if no match exceeds threshold)
     */
    public Optional<MatchResult> findBestMatch(List<String> queryKeywords, String categoryFilter) {
        if (queryKeywords == null || queryKeywords.isEmpty()) {
            return Optional.empty();
        }

        // Get candidate FAQs
        List<FaqEntry> candidates = (categoryFilter != null && !categoryFilter.isBlank())
                ? knowledgeBaseService.getFaqsByCategory(categoryFilter)
                : knowledgeBaseService.getAllFaqs();

        if (candidates.isEmpty()) {
            return Optional.empty();
        }

        // Convert query keywords to stems for comparison
        Set<String> stemmedQuery = queryKeywords.stream()
                .map(nlpService::stem)
                .collect(Collectors.toSet());

        // Also add original keywords (unstemmed) for direct matching
        Set<String> allQueryTerms = new HashSet<>(queryKeywords);
        allQueryTerms.addAll(stemmedQuery);

        MatchResult bestMatch = null;
        double bestScore = -1;

        for (FaqEntry faq : candidates) {
            double score = computeScore(faq, allQueryTerms);
            if (score > bestScore) {
                bestScore = score;
                int overlap = countOverlap(faq, allQueryTerms);
                bestMatch = new MatchResult(faq, score, overlap);
            }
        }

        if (bestMatch != null && bestScore >= confidenceThreshold) {
            logger.debug("Best match: {} with score {:.3f}", bestMatch.getFaqEntry().getId(), bestScore);
            return Optional.of(bestMatch);
        }

        logger.debug("No match above threshold {:.2f} (best score: {:.3f})",
                confidenceThreshold, bestScore);
        return Optional.empty();
    }

    /**
     * Get top N matching FAQs (for multi-result scenarios).
     */
    public List<MatchResult> findTopMatches(List<String> queryKeywords, int topN) {
        if (queryKeywords == null || queryKeywords.isEmpty()) return Collections.emptyList();

        Set<String> stemmedQuery = queryKeywords.stream()
                .map(nlpService::stem)
                .collect(Collectors.toSet());
        Set<String> allQueryTerms = new HashSet<>(queryKeywords);
        allQueryTerms.addAll(stemmedQuery);

        return knowledgeBaseService.getAllFaqs().stream()
                .map(faq -> new MatchResult(faq, computeScore(faq, allQueryTerms),
                        countOverlap(faq, allQueryTerms)))
                .filter(r -> r.getScore() >= confidenceThreshold)
                .sorted(Comparator.comparingDouble(MatchResult::getScore).reversed())
                .limit(topN)
                .collect(Collectors.toList());
    }

    // ─── Scoring Logic ─────────────────────────────────────────────────────────

    /**
     * Compute weighted overlap score between a FAQ entry and query terms.
     * 
     * Formula from SRS:
     *   score = (overlap / faqKeywords) * 0.6 + (overlap / queryTerms) * 0.4
     */
    private double computeScore(FaqEntry faq, Set<String> allQueryTerms) {
        List<String> faqKeywords = faq.getKeywords();
        if (faqKeywords == null || faqKeywords.isEmpty()) return 0.0;

        // Stem the FAQ keywords too
        Set<String> stemmedFaqKeywords = faqKeywords.stream()
                .map(nlpService::stem)
                .collect(Collectors.toSet());
        Set<String> allFaqTerms = new HashSet<>(faqKeywords);
        allFaqTerms.addAll(stemmedFaqKeywords);

        // Multi-word keyword matching (e.g. "binary search tree" as single keyword)
        int overlap = 0;
        for (String faqKw : faqKeywords) {
            // Single word: direct match
            if (!faqKw.contains(" ")) {
                String stemmedFaqKw = nlpService.stem(faqKw);
                if (allQueryTerms.contains(faqKw) || allQueryTerms.contains(stemmedFaqKw)) {
                    overlap++;
                }
            } else {
                // Multi-word: check if all words in the phrase exist in query
                String[] parts = faqKw.split("\\s+");
                boolean allMatch = Arrays.stream(parts)
                        .allMatch(p -> allQueryTerms.contains(p) || allQueryTerms.contains(nlpService.stem(p)));
                if (allMatch) overlap += 2; // multi-word match counts more
            }
        }

        // Also score based on question word overlap
        List<String> questionWords = nlpService.tokenizeRaw(faq.getQuestion());
        Set<String> stemmedQWords = questionWords.stream()
                .filter(w -> !nlpService.isStopWord(w))
                .map(nlpService::stem)
                .collect(Collectors.toSet());
        int questionOverlap = (int) allQueryTerms.stream()
                .filter(t -> stemmedQWords.contains(t) || stemmedQWords.contains(nlpService.stem(t)))
                .count();
        overlap += (int) (questionOverlap * 0.5); // question match adds 50% bonus

        int totalFaqKeywords = Math.max(faqKeywords.size(), 1);
        int totalQueryTerms = Math.max(allQueryTerms.size(), 1);

        double recall    = (double) overlap / totalFaqKeywords;
        double precision = (double) overlap / totalQueryTerms;

        // Weighted blend: 60% recall + 40% precision
        return recall * 0.6 + precision * 0.4;
    }

    /**
     * Count raw overlap between FAQ keywords and query terms.
     */
    private int countOverlap(FaqEntry faq, Set<String> queryTerms) {
        if (faq.getKeywords() == null) return 0;
        return (int) faq.getKeywords().stream()
                .filter(kw -> queryTerms.contains(kw) || queryTerms.contains(nlpService.stem(kw)))
                .count();
    }

    /**
     * Getter for the configured confidence threshold.
     */
    public double getConfidenceThreshold() { return confidenceThreshold; }
}
