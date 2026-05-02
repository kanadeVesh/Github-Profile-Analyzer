package com.analyzer.github.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Cache configuration using Caffeine (high-performance, in-memory cache).
 *
 * <p>Caches defined:
 * <ul>
 *   <li><b>profileAnalysis</b>: Full profile analysis per username (5 min TTL)</li>
 *   <li><b>repoInsights</b>:    Repository insights per username (5 min TTL)</li>
 * </ul>
 *
 * <p>Both caches use time-based expiry after write to ensure data freshness.
 * Max 500 entries per cache prevents unbounded memory growth.
 */
@Configuration
public class CacheConfig {

    /** TTL for profile data in minutes */
    private static final long CACHE_TTL_MINUTES = 5;

    /** Maximum cached entries per cache */
    private static final long MAX_CACHE_SIZE = 500;

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager(
                "profileAnalysis",
                "repoInsights"
        );
        manager.setCaffeine(caffeineSpec());
        return manager;
    }

    private Caffeine<Object, Object> caffeineSpec() {
        return Caffeine.newBuilder()
                .maximumSize(MAX_CACHE_SIZE)
                .expireAfterWrite(CACHE_TTL_MINUTES, TimeUnit.MINUTES)
                .recordStats();  // Enables cache hit/miss metrics via /actuator/metrics
    }
}