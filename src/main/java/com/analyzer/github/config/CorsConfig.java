package com.analyzer.github.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

/**
 * CORS Configuration - allows the frontend UI to call this backend API.
 *
 * During development: allows localhost:3000 (React), localhost:4200 (Angular),
 * localhost:5173 (Vite/Vue)
 *
 * In production: replace with your actual frontend domain.
 */
@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();

        // Allow credentials (cookies, auth headers)
        config.setAllowCredentials(true);

        // Allowed frontend origins - add your UI URLs here
        config.addAllowedOrigin("http://localhost:3000");   // React (CRA)
        config.addAllowedOrigin("http://localhost:4200");   // Angular
        config.addAllowedOrigin("http://localhost:5173");   // Vite / Vue
        config.addAllowedOrigin("http://localhost:8081");   // Other
        // Production: config.addAllowedOrigin("https://your-frontend-domain.com");

        // Allow all standard headers
        config.addAllowedHeader("*");

        // Allow all HTTP methods
        config.addAllowedMethod("GET");
        config.addAllowedMethod("POST");
        config.addAllowedMethod("PUT");
        config.addAllowedMethod("DELETE");
        config.addAllowedMethod("OPTIONS");

        // Cache preflight response for 1 hour (reduces OPTIONS requests)
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);

        return new CorsFilter(source);
    }
}