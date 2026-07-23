# CacheLayer

A Java caching service built with Spring Boot to reduce database load, exposing a REST API for
`get`, `set`, and `evict` operations. Implements **LRU eviction** with **TTL expiration** to keep
cache size bounded and remove stale entries, and demonstrates the **cache-aside pattern**
(check cache first, fall back to the database on a miss, then populate the cache for next time).

## Why this exists

This project backs up the resume bullets:
- Built a Java caching service with Spring Boot to reduce database load, with a REST API for get, set, and evict operations.
- Implemented LRU eviction with TTL expiration to keep the cache size bounded and remove stale entries.
- Added cache-aside logic — check cache first, fall back to the database on a miss, then store the result for next time.

## How it works

- **`LruCache<K, V>`** — the core data structure. Backed by a `LinkedHashMap` in access-order mode
  (so every read/write reorders entries), with `removeEldestEntry()` evicting the least-recently-used
  entry once the configured capacity is exceeded. Each entry also carries an expiry timestamp; expired
  entries are removed lazily on read. Thread-safe via a single `ReentrantLock`.
- **`MockDataStore`** — stands in for a real database (e.g. Postgres/DynamoDB). Reads/writes have an
  artificial delay so the cache's benefit is visible in the demo endpoints.
- **`CacheAsideService`** — implements the cache-aside pattern: check the cache, and only hit the
  "database" on a miss, then populate the cache with the result.

## Endpoints

### Direct cache access
| Method | Path | Description |
|---|---|---|
| GET | `/cache/{key}` | Read a value directly from the cache (404 if missing/expired) |
| PUT | `/cache/{key}` | Store a value (`{"value": "..."}`) directly in the cache |
| DELETE | `/cache/{key}` | Evict a key from the cache |
| GET | `/cache/stats` | Hit/miss/eviction counters and current size |

### Cache-aside demo (backed by the mock database)
| Method | Path | Description |
|---|---|---|
| GET | `/data/{key}` | Cache-aside read — checks cache first, falls back to the "DB" on a miss |
| PUT | `/data/{key}` | Writes to the "DB" and invalidates the cached copy |

Seeded demo keys: `user:1`, `user:2`, `user:3`.

## Try it locally

```bash
mvn spring-boot:run
```

```bash
# First call is slow and comes from the "database"
curl http://localhost:8080/data/user:1
# {"key":"user:1","value":"Aakash Tiwari","source":"database","latencyMillis":150}

# Second call is fast and comes from the cache
curl http://localhost:8080/data/user:1
# {"key":"user:1","value":"Aakash Tiwari","source":"cache","latencyMillis":0}

# Direct cache operations
curl -X PUT http://localhost:8080/cache/foo -H "Content-Type: application/json" -d '{"value":"bar"}'
curl http://localhost:8080/cache/foo
curl -X DELETE http://localhost:8080/cache/foo

# Stats
curl http://localhost:8080/cache/stats
```

## Run tests

```bash
mvn test
```

Covers LRU eviction order, TTL expiration, manual eviction, and hit/miss/eviction stats
(`src/test/java/com/aakash/cachelayer/cache/LruCacheTest.java`).

## Configuration

`src/main/resources/application.properties`:

```properties
cachelayer.capacity=100              # max entries before LRU eviction
cachelayer.ttl-seconds=60            # entry lifetime
cachelayer.simulated-db-latency-millis=150   # artificial DB latency for the demo
```

## Tech stack

Java 17, Spring Boot 3.3 (Web, Actuator), Maven, JUnit 5.

## Possible extensions

- Swap `MockDataStore` for a real PostgreSQL/DynamoDB repository.
- Move the in-memory `LruCache` to Redis for a true multi-instance/distributed cache.
- Add a scheduled background reaper instead of lazy (on-read) TTL expiration.
