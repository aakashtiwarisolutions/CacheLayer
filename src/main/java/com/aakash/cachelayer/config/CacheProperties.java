package com.aakash.cachelayer.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "cachelayer")
public class CacheProperties {

    /** Max number of entries held before LRU eviction kicks in. */
    private int capacity = 100;

    /** Time-to-live for each entry, in seconds. */
    private long ttlSeconds = 60;

    /** Simulated latency (ms) for the mock "database" used in the cache-aside demo. */
    private long simulatedDbLatencyMillis = 150;

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public long getTtlSeconds() {
        return ttlSeconds;
    }

    public void setTtlSeconds(long ttlSeconds) {
        this.ttlSeconds = ttlSeconds;
    }

    public long getSimulatedDbLatencyMillis() {
        return simulatedDbLatencyMillis;
    }

    public void setSimulatedDbLatencyMillis(long simulatedDbLatencyMillis) {
        this.simulatedDbLatencyMillis = simulatedDbLatencyMillis;
    }
}
