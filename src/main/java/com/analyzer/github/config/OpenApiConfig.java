package com.analyzer.github.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI 3.0 / Swagger UI configuration.
 * Access Swagger UI at: http://localhost:8080/swagger-ui
 */
@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    @Bean
    public OpenAPI gitHubAnalyzerOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("GitHub Profile Analyzer API")
                        .description("""
                                ## Overview
                                A production-ready REST API for analyzing GitHub user profiles.
                                
                                ## Features
                                - **Profile Analysis**: Retrieve followers, repos, and key profile metrics
                                - **Repository Insights**: Language breakdown, star counts, activity tracking
                                - **Skill Detection**: Automatically infer tech skills from language usage
                                - **Developer Score**: Custom 0-100 scoring algorithm with level classification
                                - **Recommendations**: Actionable suggestions to improve your GitHub presence
                                
                                ## Rate Limits
                                - Without token: 60 requests/hour
                                - With token: 5000 requests/hour (set `GITHUB_TOKEN` env variable)
                                
                                ## Caching
                                Responses are cached for **5 minutes** to reduce GitHub API calls.
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("GitHub Profile Analyzer")
                                .email("support@github-analyzer.com")
                                .url("https://github.com/github-profile-analyzer"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort)
                                .description("Local Development Server")
                ))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .name("bearerAuth")
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Optional: GitHub Personal Access Token for higher rate limits")));
    }
}