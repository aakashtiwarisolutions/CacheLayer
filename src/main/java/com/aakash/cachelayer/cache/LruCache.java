package com.aakash.cachelayer.cache;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

/**
 * A bounded, thread-safe LRU cache with per-entry TTL expiration.
 *
 * Backed by a LinkedHashMap in access-order mode, which naturally maintains
 * least-recently-used ordering: every get() or put() moves the entry to the
 * end, and removeEldestEntry() evicts the front entry once we're over capacity.
 *
 * TTL is enforced lazily: an entry is checked for expiry on read, and a
 * background-free "reap on access" strategy is used rather than a scheduled
 * thread, to keep the implementation simple and dependency-free.
 */
public class LruCache<K, V> {

    private final int capacity;
    private final long ttlMillis;
    private final LinkedHashMap<K, CacheEntry<V>> store;
    private final ReentrantLock lock = new ReentrantLock();

    // Basic stats, useful for the /cache/stats endpoint.
    private long hitCount = 0;
    private long missCount = 0;
    private long evictionCount = 0;

    public LruCache(int capacity, long ttlMillis) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        this.capacity = capacity;
        this.ttlMillis = ttlMillis;

        // accessOrder=true reorders entries on get(), not just put()
        this.store = new LinkedHashMap<>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<K, CacheEntry<V>> eldest) {
                boolean shouldEvict = size() > LruCache.this.capacity;
                if (shouldEvict) {
                    evictionCount++;
                }
                return shouldEvict;
            }
        };
    }

    public V get(K key) {
        lock.lock();
        try {
            CacheEntry<V> entry = store.get(key);
            if (entry == null) {
                missCount++;
                return null;
            }
            if (entry.isExpired(System.currentTimeMillis())) {
                store.remove(key);
                missCount++;
                return null;
            }
            hitCount++;
            return entry.getValue();
        } finally {
            lock.unlock();
        }
    }

    public void put(K key, V value) {
        lock.lock();
        try {
            long expiresAt = System.currentTimeMillis() + ttlMillis;
            store.put(key, new CacheEntry<>(value, expiresAt));
        } finally {
            lock.unlock();
        }
    }

    public boolean evict(K key) {
        lock.lock();
        try {
            return store.remove(key) != null;
        } finally {
            lock.unlock();
        }
    }

    public int size() {
        lock.lock();
        try {
            return store.size();
        } finally {
            lock.unlock();
        }
    }

    public void clear() {
        lock.lock();
        try {
            store.clear();
        } finally {
            lock.unlock();
        }
    }

    public CacheStats stats() {
        lock.lock();
        try {
            return new CacheStats(store.size(), capacity, hitCount, missCount, evictionCount);
        } finally {
            lock.unlock();
        }
    }

    public record CacheStats(int size, int capacity, long hits, long misses, long evictions) {
    }
}
