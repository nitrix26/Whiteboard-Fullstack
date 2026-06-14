package com.whiteboard.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

/**
 * Allows the React frontend (running on a different port) to call this API.
 *
 * Dev defaults:
 *   http://localhost:3000  — Create React App dev server
 *   http://localhost:5173  — Vite dev server (if you ever migrate)
 *
 * For production, replace these with your actual domain(s).
 */
@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();

        // ── Allowed origins ────────────────────────────────────────────────
        config.setAllowedOrigins(List.of(
                "http://localhost:3000",   // CRA dev
                "http://localhost:5173"    // Vite dev
        ));

        // ── Allowed methods ────────────────────────────────────────────────
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));

        // ── Allowed headers ────────────────────────────────────────────────
        config.setAllowedHeaders(List.of("*"));

        // ── Credentials (cookies / Authorization header) ───────────────────
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);

        return new CorsFilter(source);
    }
}
