package com.aakash.cachelayer.service;

import com.aakash.cachelayer.config.CacheProperties;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Stands in for a real database (e.g. Postgres). Reads are artificially
 * slowed down so the benefit of the cache-aside path is easy to observe
 * (see CacheAsideService and the response's "source" + "latencyMillis" fields).
 */
@Service
public class MockDataStore {

    private final Map<String, String> table = new ConcurrentHashMap<>();
    private final CacheProperties properties;

    public MockDataStore(CacheProperties properties) {
        this.properties = properties;
        // Seed a few records so the demo endpoint works out of the box.
        table.put("user:1", "Aakash Tiwari");
        table.put("user:2", "Jordan Lee");
        table.put("user:3", "Priya Nair");
    }

    public String read(String key) {
        simulateLatency();
        return table.get(key);
    }

    public void write(String key, String value) {
        simulateLatency();
        table.put(key, value);
    }

    private void simulateLatency() {
        try {
            Thread.sleep(properties.getSimulatedDbLatencyMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
