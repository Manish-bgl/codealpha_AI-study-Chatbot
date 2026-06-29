package com.aichatbot.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * AppConfig — Spring MVC configuration.
 * 
 * Configures:
 * - CORS (Cross-Origin Resource Sharing) — allow all origins for development
 * - Static resource serving (serves index.html and static files)
 * - Scheduling enabled for session cleanup
 * - Root URL redirect to index.html
 */
@Configuration
@EnableScheduling
public class AppConfig implements WebMvcConfigurer {

    /**
     * CORS configuration — allow all origins, methods, and headers.
     * Restricts to specific origins in production deployment.
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .maxAge(3600);
    }

    /**
     * Serve static resources (HTML, CSS, JS) from the resources/static directory.
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .setCachePeriod(3600);
    }

    /**
     * Redirect root URL to index.html.
     */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addRedirectViewController("/", "/index.html");
    }
}
