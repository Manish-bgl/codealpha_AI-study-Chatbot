package com.aichatbot.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * NlpService — Full NLP pipeline for processing user input.
 * 
 * Pipeline stages:
 *   1. Normalization (lowercase, trim, punctuation removal)
 *   2. Tokenization (split into words)
 *   3. Stop-word removal
 *   4. Stemming (simple suffix-stripping)
 *   5. Keyword extraction (returns meaningful terms)
 */
@Service
public class NlpService {

    private static final Logger logger = LoggerFactory.getLogger(NlpService.class);

    @Value("${chatbot.stopwords.path}")
    private Resource stopwordsResource;

    private Set<String> stopwords = new HashSet<>();

    // Pattern for removing non-alphanumeric characters (keep spaces)
    private static final Pattern PUNCTUATION_PATTERN = Pattern.compile("[^a-z0-9\\s]");
    private static final Pattern WHITESPACE_PATTERN = Pattern.compile("\\s+");

    // ─── Initialization ────────────────────────────────────────────────────────

    @PostConstruct
    public void loadStopWords() {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(stopwordsResource.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Arrays.stream(line.trim().split("\\s+"))
                        .filter(w -> !w.isBlank())
                        .forEach(w -> stopwords.add(w.toLowerCase()));
            }
            logger.info("Loaded {} stop words", stopwords.size());
        } catch (Exception e) {
            logger.warn("Could not load stop words file: {}", e.getMessage());
            // Load default stop words
            stopwords.addAll(Arrays.asList(
                    "a", "an", "the", "is", "are", "was", "were", "be", "been",
                    "have", "has", "do", "does", "did", "will", "would", "could",
                    "should", "may", "might", "can", "in", "on", "at", "by", "for",
                    "with", "about", "of", "to", "and", "i", "it", "what", "how",
                    "when", "where", "why", "who", "which", "this", "that", "me"
            ));
        }
    }

    // ─── NLP Pipeline ─────────────────────────────────────────────────────────

    /**
     * Full NLP pipeline: normalize → tokenize → remove stop words → stem → return keywords.
     * 
     * @param text Raw user input
     * @return List of extracted meaningful keywords
     */
    public List<String> extractKeywords(String text) {
        if (text == null || text.isBlank()) return Collections.emptyList();

        // Stage 1: Normalize
        String normalized = normalize(text);

        // Stage 2: Tokenize
        List<String> tokens = tokenize(normalized);

        // Stage 3: Remove stop words
        List<String> filteredTokens = removeStopWords(tokens);

        // Stage 4: Stem each token
        List<String> stemmedTokens = filteredTokens.stream()
                .map(this::stem)
                .filter(t -> t.length() >= 2)  // remove single chars
                .collect(Collectors.toList());

        // Remove duplicates while preserving order
        return stemmedTokens.stream().distinct().collect(Collectors.toList());
    }

    /**
     * Stage 1: Normalize text — lowercase, trim, remove punctuation.
     */
    public String normalize(String text) {
        if (text == null) return "";
        String lower = text.toLowerCase().trim();
        String noPunct = PUNCTUATION_PATTERN.matcher(lower).replaceAll(" ");
        return WHITESPACE_PATTERN.matcher(noPunct).replaceAll(" ").trim();
    }

    /**
     * Stage 2: Tokenize — split normalized text into individual words.
     */
    public List<String> tokenize(String normalizedText) {
        if (normalizedText == null || normalizedText.isBlank()) return Collections.emptyList();
        return Arrays.asList(normalizedText.split("\\s+"));
    }

    /**
     * Stage 3: Remove stop words from token list.
     */
    public List<String> removeStopWords(List<String> tokens) {
        return tokens.stream()
                .filter(token -> !stopwords.contains(token))
                .collect(Collectors.toList());
    }

    /**
     * Stage 4: Simple suffix-stripping stemmer.
     * Handles common English suffixes: -ing, -tion, -ed, -er, -ly, -ness, -ment, -ies, -es, -s
     */
    public String stem(String word) {
        if (word == null || word.length() <= 3) return word;

        // Order matters: check longer suffixes first
        if (word.endsWith("tion") && word.length() > 6)    return word.substring(0, word.length() - 4);
        if (word.endsWith("ment") && word.length() > 6)    return word.substring(0, word.length() - 4);
        if (word.endsWith("ness") && word.length() > 6)    return word.substring(0, word.length() - 4);
        if (word.endsWith("ing") && word.length() > 5)     return word.substring(0, word.length() - 3);
        if (word.endsWith("ies") && word.length() > 4)     return word.substring(0, word.length() - 3) + "y";
        if (word.endsWith("ied") && word.length() > 4)     return word.substring(0, word.length() - 3) + "y";
        if (word.endsWith("ed") && word.length() > 4)      return word.substring(0, word.length() - 2);
        if (word.endsWith("er") && word.length() > 4)      return word.substring(0, word.length() - 2);
        if (word.endsWith("ly") && word.length() > 4)      return word.substring(0, word.length() - 2);
        if (word.endsWith("es") && word.length() > 3)      return word.substring(0, word.length() - 2);
        if (word.endsWith("s") && word.length() > 3 && !word.endsWith("ss")) {
            return word.substring(0, word.length() - 1);
        }

        return word;
    }

    /**
     * Tokenize without stemming (for raw keyword matching).
     */
    public List<String> tokenizeRaw(String text) {
        return tokenize(normalize(text));
    }

    /**
     * Check if a word is a stop word.
     */
    public boolean isStopWord(String word) {
        return stopwords.contains(word.toLowerCase());
    }

    /**
     * Get the full list of stop words loaded.
     */
    public Set<String> getStopwords() {
        return Collections.unmodifiableSet(stopwords);
    }
}
