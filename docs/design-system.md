# System Design (MVP)

## 1. Overview
A Spring Boot (Java) hexagonal architecture service providing URL shortening & redirect with custom alias, API key auth, in-memory cache, PostgreSQL persistence, and basic analytics (click counts with hashed IP & UA).

## 2. High-Level Flow
Shorten:
Client -> REST POST /api/v1/shorten (API Key) -> Validation -> ID/alias selection -> Persist (Postgres) -> Cache populate -> Return short URL.
Redirect:
Browser -> GET /{code} -> Cache lookup -> (miss) DB lookup -> Record click async -> Redirect 301.

## 3. Logical Components
- API Layer (Controllers)
- Application Services (ShortenService, RedirectService, AnalyticsService)
- Domain Model (ShortUrl, ClickEvent)
- Persistence (Repository via Spring Data / JDBC)
- Cache (Caffeine) for code -> long URL
- Security Filter (API key verification for protected endpoints)
- Rate Limiter (in-memory token bucket per API key) - simple initial implementation
- Metrics (Prometheus via Micrometer)

## 4. Data Model (Initial)
Table: short_url
- id (PK, bigint or surrogate)  [optional if we use code as PK]
- code (varchar(16)) UNIQUE NOT NULL
- long_url (text) NOT NULL
- created_at (timestamptz) NOT NULL
- created_by_key (varchar(64))
- custom_alias (boolean) default false
- click_count (bigint) default 0 (may be eventually consistent)

Table: click_event (optional deferred if aggregation inline)
- id bigserial PK
- code varchar(16) NOT NULL
- ts timestamptz NOT NULL
- ip_hash char(64) NULL
- user_agent text NULL
(Index on code, ts)

For MVP we may skip click_event and just increment click_count; later we can add event table + async processing.

## 5. ID / Code Generation
Generate 64-bit random value -> encode Base62 -> ensure length 8 -> collision check (retry up to N times). Custom alias bypasses generation if available.

## 6. Caching Strategy
- Caffeine cache (size ~ 1M entries configurable, TTL none / refresh on write)
- On shorten: put in cache.
- On redirect: read; if miss, DB load then cache.
- Invalidation not needed (immutable mapping).

## 7. Rate Limiting
In-memory token bucket: capacity & refill rate per API key (configurable: e.g., 60 req/min shorten). Future: distributed limiter (Redis).

## 8. API Endpoints (Draft)
POST /api/v1/shorten
Request: { "url": "https://...", "alias": "optional-custom" }
Response: { "code": "abc123xy", "shortUrl": "http://localhost:8080/abc123xy", "longUrl": "..." }
Errors: 400 invalid URL, 409 alias taken, 429 rate limit, 401 invalid API key.

GET /{code}
Redirect 301 to original long URL. 404 if not found.

GET /api/v1/metrics (exposed via /actuator/prometheus or similar)

(Analytics endpoint optional later.)

## 9. Security
- API key header: X-API-Key
- Static list in application configuration (application.yml) hashed or plain (start plain for speed, separate secret file later)

## 10. Observability (Metrics Names)
- url_shorten_requests_total{status="success|error"}
- url_redirect_requests_total{status}
- url_redirect_cache_hit_total
- url_redirect_cache_miss_total
- url_shorten_latency_seconds (histogram)

## 11. Exceptions Handling
Global exception handler translating domain exceptions to REST errors (JSON).

## 12. Build & Dependencies
- Spring Boot 3.x (Java 17 for local environment; can upgrade to 21 later)
- Spring Web
- Spring Data JDBC (or JPA) -> choose JDBC for simplicity/performance
- PostgreSQL driver
- Caffeine cache
- Micrometer + Prometheus
- Flyway for migrations
- JUnit 5 + Testcontainers (later for integration tests)

## 13. Migration Plan
V1__init.sql: create short_url table
V2__click_event.sql (later) if needed

## 14. Future Enhancements
- Redis external cache
- Async click event queue (Kafka / internal buffer)
- OpenTelemetry tracing
- UI portal for analytics
- TTL & link disabling
- API key rotation / DB table

## 15. Risks & Mitigation
- Cache stampede: Low risk due to single lookup; can add synchronized load.
- Collision: Very low; add retry loop with max attempts.
- Memory pressure: Tune Caffeine size and metrics.

## 16. Sequence Diagrams (Textual)
Shorten:
User -> Controller -> ShortenService -> CodeGenerator -> Repository(save) -> Cache(put) -> return.
Redirect:
User -> Controller -> Cache(get) -> (miss) Repository(find) -> Cache(put) -> Analytics(increment) -> 301 Redirect.

## 17. Testing Strategy
- Unit: Code generation, validation, rate limiter, service logic.
- Integration: Controller + repository (Testcontainers Postgres) later.
- Performance (later): JMH microbench for code generation & redirect path.

