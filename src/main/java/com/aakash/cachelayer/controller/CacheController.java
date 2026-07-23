package com.aakash.cachelayer.controller;

import com.aakash.cachelayer.cache.LruCache;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Direct cache access: GET / PUT / DELETE against the LRU+TTL cache.
 * No database involved here - see CacheAsideController for the
 * check-cache-then-fall-back-to-db flow.
 */
@RestController
@RequestMapping("/cache")
public class CacheController {

    private final LruCache<String, String> cache;

    public CacheController(LruCache<String, String> cache) {
        this.cache = cache;
    }

    @GetMapping("/{key}")
    public ResponseEntity<?> get(@PathVariable String key) {
        String value = cache.get(key);
        if (value == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("key", key, "message", "not found or expired"));
        }
        return ResponseEntity.ok(Map.of("key", key, "value", value));
    }

    @PutMapping("/{key}")
    public ResponseEntity<?> set(@PathVariable String key, @RequestBody Map<String, String> body) {
        String value = body.get("value");
        if (value == null || value.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "\"value\" is required"));
        }
        cache.put(key, value);
        return ResponseEntity.ok(Map.of("key", key, "value", value, "message", "stored"));
    }

    @DeleteMapping("/{key}")
    public ResponseEntity<?> evict(@PathVariable String key) {
        boolean removed = cache.evict(key);
        if (!removed) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("key", key, "message", "not found"));
        }
        return ResponseEntity.ok(Map.of("key", key, "message", "evicted"));
    }

    @GetMapping("/stats")
    public ResponseEntity<?> stats() {
        return ResponseEntity.ok(cache.stats());
    }
}
