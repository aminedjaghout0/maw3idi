package com.aminedjaghout.maw3idi.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Cross-origin access for the split deployment: the web UI can live on
 * a different origin (e.g. Vercel) than the API (e.g. Render). The
 * allowed origin(s) come from configuration; empty = same-origin only
 * (the default local setup, no CORS headers needed).
 *
 * Set via: CORS_ALLOWED_ORIGINS=https://maw3idi.vercel.app (comma-separated
 * for multiple origins).
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.cors.allowed-origins:}")
    private String allowedOrigins;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        if (allowedOrigins == null || allowedOrigins.isBlank()) {
            return; // same-origin deployment: nothing to allow
        }
        registry.addMapping("/api/**")
                .allowedOrigins(allowedOrigins.split(","))
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .maxAge(3600);
    }
}
