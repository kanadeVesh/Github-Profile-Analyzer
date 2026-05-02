package com.analyzer.github.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Strongly-typed configuration properties for the GitHub API and scoring logic.
 * Bound automatically from application.yml via @ConfigurationProperties.
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "github")
public class GitHubProperties {

    private Api api = new Api();
    private WebClientConfig webclient = new WebClientConfig();

    @Getter
    @Setter
    public static class Api {
        private String baseUrl = "https://api.github.com";
        private String token = "";
    }

    @Getter
    @Setter
    public static class WebClientConfig {
        private int connectTimeout = 5000;
        private int readTimeout = 10000;
        private int maxRetries = 2;
        private long retryDelayMs = 500;
    }
}