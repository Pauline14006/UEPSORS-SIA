package com.uep.sors.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** In-memory cache used when REDIS_URL is not set (local development and tests). */
@Configuration
@ConditionalOnExpression("'${REDIS_URL:}'.isBlank()")
public class LocalCacheConfig {

    @Bean
    public CacheManager cacheManager() {
        return new ConcurrentMapCacheManager(CacheConfig.ORGANIZATIONS, CacheConfig.ORGANIZATION,
                CacheConfig.EVENTS, CacheConfig.ARTICLES);
    }
}
