package com.analyzer.github.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Async thread pool configuration for background processing.
 *
 * <p>Named "taskExecutor" — used by @Async annotated methods.
 * Tuned for I/O-bound workloads (GitHub API calls).
 */
@Configuration
public class AsyncConfig {

    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);         // Minimum threads always alive
        executor.setMaxPoolSize(20);         // Maximum concurrent threads
        executor.setQueueCapacity(100);      // Queue before rejecting
        executor.setThreadNamePrefix("github-async-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }
}