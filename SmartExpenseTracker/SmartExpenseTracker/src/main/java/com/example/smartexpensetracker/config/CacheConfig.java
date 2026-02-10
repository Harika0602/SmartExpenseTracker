package com.example.smartexpensetracker.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
public class CacheConfig {

    @Bean
    public Caffeine<Object, Object> caffeineConfig() {
        return Caffeine.newBuilder()
                .expireAfterWrite(10, TimeUnit.MINUTES) // cache expires after 10 min
                .maximumSize(1000)                     // max 1000 entries
                .recordStats();                        // enable stats
    }

    @Bean
    public CacheManager cacheManager(Caffeine<Object, Object> caffeine) {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(
                "expensesById",
                "expensesByUser",
                "expensesPaginated",
                "auditLogs",
                "usersByUsername",
                "allUsers"
        );
        cacheManager.setCaffeine(caffeine);
        return cacheManager;
    }
}
