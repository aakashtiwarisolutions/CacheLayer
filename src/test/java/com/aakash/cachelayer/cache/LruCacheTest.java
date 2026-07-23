package com.aakash.cachelayer.cache;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LruCacheTest {

    @Test
    void putAndGet_returnsStoredValue() {
        LruCache<String, String> cache = new LruCache<>(3, 10_000);
        cache.put("a", "1");
        assertEquals("1", cache.get("a"));
    }

    @Test
    void get_missingKey_returnsNull() {
        LruCache<String, String> cache = new LruCache<>(3, 10_000);
        assertNull(cache.get("missing"));
    }

    @Test
    void evictsLeastRecentlyUsed_whenOverCapacity() {
        LruCache<String, String> cache = new LruCache<>(2, 10_000);
        cache.put("a", "1");
        cache.put("b", "2");
        cache.get("a");        // "a" is now most recently used, "b" is least
        cache.put("c", "3");   // should evict "b"

        assertEquals("1", cache.get("a"));
        assertNull(cache.get("b"));
        assertEquals("3", cache.get("c"));
        assertEquals(2, cache.size());
    }

    @Test
    void expiresEntry_afterTtlElapses() throws InterruptedException {
        LruCache<String, String> cache = new LruCache<>(3, 50); // 50ms TTL
        cache.put("a", "1");
        assertEquals("1", cache.get("a"));

        Thread.sleep(80);

        assertNull(cache.get("a"), "entry should have expired after TTL");
    }

    @Test
    void evict_removesEntryImmediately() {
        LruCache<String, String> cache = new LruCache<>(3, 10_000);
        cache.put("a", "1");
        assertTrue(cache.evict("a"));
        assertNull(cache.get("a"));
        assertFalse(cache.evict("a")); // already gone
    }

    @Test
    void stats_reflectHitsMissesAndEvictions() {
        LruCache<String, String> cache = new LruCache<>(1, 10_000);
        cache.put("a", "1");
        cache.get("a");          // hit
        cache.get("nope");       // miss
        cache.put("b", "2");     // evicts "a"

        LruCache.CacheStats stats = cache.stats();
        assertEquals(1, stats.hits());
        assertEquals(1, stats.misses());
        assertEquals(1, stats.evictions());
        assertEquals(1, stats.size());
    }
}
