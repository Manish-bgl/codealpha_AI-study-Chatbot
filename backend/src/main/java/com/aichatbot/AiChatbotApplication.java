package com.aichatbot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * AI Study Chatbot - Spring Boot Application Entry Point
 * 
 * Architecture: 3-Tier MVC
 * - Presentation Layer: Static HTML/CSS/JS web interface
 * - Business Logic Layer: NLP Pipeline + FAQ Engine
 * - Data Layer: JSON Knowledge Basealhost:8080
 * 15:51:39.596 [main] INFO  com.aichatbot.AiChatbotApplication -   API available at: http://lo
 * 
 * @author AI Study Chatbot Project
 * @version 1.0.0
 */
@SpringBootApplication
public class AiChatbotApplication {

    private static final Logger logger = LoggerFactory.getLogger(AiChatbotApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(AiChatbotApplication.class, args);
        logger.info("=================================================");
        logger.info("  AI Study Chatbot started successfully!");
        logger.info("  Open browser at: http://localhost:8080");
        logger.info("  API available at: http://localhost:8080/api");
        logger.info("=================================================");
    }
}
