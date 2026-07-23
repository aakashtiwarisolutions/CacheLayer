package com.aakash.cachelayer.config;

import com.aakash.cachelayer.cache.LruCache;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CacheConfig {

    @Bean
    public LruCache<String, String> lruCache(CacheProperties props) {
        long ttlMillis = props.getTtlSeconds() * 1000;
        return new LruCache<>(props.getCapacity(), ttlMillis);
    }
}
