package com.aichatbot.model;

import java.util.List;

/**
 * FaqEntry — represents a single FAQ record from the knowledge base.
 * Each entry has an ID, category, question, keywords, answer, and related topics.
 */
public class FaqEntry {

    private String id;
    private String category;
    private String question;
    private List<String> keywords;
    private String answer;
    private List<String> relatedTopics;

    // ─── Constructors ──────────────────────────────────────────────────────────

    public FaqEntry() {}

    public FaqEntry(String id, String category, String question,
                    List<String> keywords, String answer, List<String> relatedTopics) {
        this.id = id;
        this.category = category;
        this.question = question;
        this.keywords = keywords;
        this.answer = answer;
        this.relatedTopics = relatedTopics;
    }

    // ─── Getters & Setters ─────────────────────────────────────────────────────

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public List<String> getKeywords() { return keywords; }
    public void setKeywords(List<String> keywords) { this.keywords = keywords; }

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }

    public List<String> getRelatedTopics() { return relatedTopics; }
    public void setRelatedTopics(List<String> relatedTopics) { this.relatedTopics = relatedTopics; }

    @Override
    public String toString() {
        return "FaqEntry{id='" + id + "', category='" + category + "', question='" + question + "'}";
    }
}
