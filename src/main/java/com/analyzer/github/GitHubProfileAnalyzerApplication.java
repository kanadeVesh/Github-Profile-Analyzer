package com.analyzer.github;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableCaching
@EnableAsync
public class GitHubProfileAnalyzerApplication extends SpringBootServletInitializer {

    /**
     * Used when deployed as WAR on external Tomcat/server
     */
    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(GitHubProfileAnalyzerApplication.class);
    }

    /**
     * Used when running locally with embedded Tomcat
     */
    public static void main(String[] args) {
        SpringApplication.run(GitHubProfileAnalyzerApplication.class, args);
    }
}