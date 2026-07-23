package com.aakash.cachelayer.service;

import com.aakash.cachelayer.cache.LruCache;
import com.aakash.cachelayer.model.LookupResult;
import org.springframework.stereotype.Service;

@Service
public class CacheAsideService {

    private final LruCache<String, String> cache;
    private final MockDataStore dataStore;

    public CacheAsideService(LruCache<String, String> cache, MockDataStore dataStore) {
        this.cache = cache;
        this.dataStore = dataStore;
    }

    /**
     * Cache-aside read: check the cache first; on a miss, fall back to the
     * "database", then populate the cache so the next read is fast.
     */
    public LookupResult get(String key) {
        long start = System.currentTimeMillis();

        String cached = cache.get(key);
        if (cached != null) {
            long elapsed = System.currentTimeMillis() - start;
            return new LookupResult(key, cached, "cache", elapsed);
        }

        String fromDb = dataStore.read(key);
        long elapsed = System.currentTimeMillis() - start;

        if (fromDb != null) {
            cache.put(key, fromDb);
        }
        return new LookupResult(key, fromDb, "database", elapsed);
    }

    /** Writes go straight to the "database" and invalidate the cached copy. */
    public void write(String key, String value) {
        dataStore.write(key, value);
        cache.evict(key);
    }
}
