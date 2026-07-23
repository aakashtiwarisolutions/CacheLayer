package com.aakash.cachelayer.controller;

import com.aakash.cachelayer.model.LookupResult;
import com.aakash.cachelayer.service.CacheAsideService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Demonstrates the cache-aside pattern end to end:
 *  1. GET /data/{key}  -> check cache; on miss, read the "database" and populate the cache
 *  2. PUT /data/{key}  -> write to the "database" and invalidate the cached copy
 *
 * Try GET /data/user:1 twice in a row - the first call will be slow
 * ("source": "database"), the second will be fast ("source": "cache").
 */
@RestController
@RequestMapping("/data")
public class CacheAsideController {

    private final CacheAsideService cacheAsideService;

    public CacheAsideController(CacheAsideService cacheAsideService) {
        this.cacheAsideService = cacheAsideService;
    }

    @GetMapping("/{key}")
    public ResponseEntity<LookupResult> get(@PathVariable String key) {
        LookupResult result = cacheAsideService.get(key);
        if (result.value() == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(result);
        }
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{key}")
    public ResponseEntity<?> put(@PathVariable String key, @RequestBody Map<String, String> body) {
        String value = body.get("value");
        if (value == null || value.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "\"value\" is required"));
        }
        cacheAsideService.write(key, value);
        return ResponseEntity.ok(Map.of("key", key, "value", value, "message", "written to database, cache invalidated"));
    }
}
