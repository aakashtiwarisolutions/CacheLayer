package com.aakash.cachelayer.model;

/**
 * @param source either "cache" or "database" - lets callers (and demos) see
 *               the cache-aside pattern working in real time.
 */
public record LookupResult(String key, String value, String source, long latencyMillis) {
}
