package com.aakash.cachelayer.cache;

/**
 * Wraps a cached value together with the timestamp (epoch millis) at which it expires.
 */
public class CacheEntry<V> {

    private final V value;
    private final long expiresAtMillis;

    public CacheEntry(V value, long expiresAtMillis) {
        this.value = value;
        this.expiresAtMillis = expiresAtMillis;
    }

    public V getValue() {
        return value;
    }

    public boolean isExpired(long nowMillis) {
        return nowMillis >= expiresAtMillis;
    }
}
