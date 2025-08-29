# Requirements (Draft v0.1)

## 1. Goal
Provide a reliable, low-latency URL shortening service that maps long original URLs to compact short aliases and redirects users when accessed.

## 2. Core Functional Requirements (to validate with user)
1. Create Short URL: Given a valid long URL, return a short URL (auto-generated code).
2. Redirect: Accessing the short URL issues HTTP redirect (301 for permanent default; potential 302 if future TTL or analytics experiment).
3. Custom Alias: (Pending clarification) Option for client-provided slug instead of generated ID. User asked "What does custom alias mean?" (See note below.)
4. Expiration / TTL: Not required in MVP (user opted out); design extensible for future.
5. Analytics (MVP): Capture click event with timestamp, client IP (hashed/anonymized), user-agent string; store aggregated counts.
6. Bulk Operations: Not in MVP (explicitly excluded).
7. Delivery Interfaces: REST API (primary). Minimal web UI can be deferred.
8. Rate Limiting: Enforce per API key (and possibly IP) to prevent abuse.
9. Validation: Reject malformed/ disallowed URLs (protocol allow-list: http, https; optional domain blacklist TBD).
10. Authentication: API Key required for shorten endpoint; redirect is public.

## 3. Non-Functional Requirements (draft)
- Latency: < 50ms p95 redirect locally; design to stay < 30ms server-side compute (excluding network) at scale.
- Availability: Reads effectively 100% target (practical SLA 99.99% read). Writes can tolerate occasional downtime (initial SLA 99% write acceptable). Future multi-AZ for higher resilience.
- Consistency: Strong consistency for mapping creation; eventual consistency fine for analytics and cache invalidation.
- Scalability: MVP traffic ~16.7 writes/sec and ~1670 reads/sec (100:1). Design path to 100M links & 10K reads/sec.
- Security: API key auth; potential future HMAC-signed keys. Sanitize inputs, enforce HTTPS (when deployed beyond localhost), anonymize IP (hash + salt) for analytics.
- Observability: Prometheus metrics (redirect_count, shorten_latency_histogram, cache_hit_ratio). Structured JSON logs. Tracing optional (OpenTelemetry integration placeholder).
- Cost: Optimize for low ops overhead; prefer single primary datastore + Redis cache (or in-memory Caffeine initially).
- Extensibility: Add TTL, custom alias, analytics enrichment without reworking core ID model.

## 4. Constraints / Assumptions (to confirm)
- No user accounts needed initially (API keys managed via config/DB table).
- Initial deployment: local Spring Boot app; containerization later; AWS future target.
- Language: Java (Spring Boot) confirmed.
- Persistence: Under evaluation (options: Postgres, MySQL, Redis+RDB/AOF, Cassandra, DynamoDB (future AWS), or combination). Must sustain high read ratio efficiently.
- Short code generation length to balance collision probability vs URL brevity (likely 7-8 chars base62 for MVP).

## 5. Open Questions
1. Custom Alias: Should we enable user-provided slug in MVP or defer entirely? (User asked for clarification.)
2. Compliance: Any specific jurisdictional privacy requirements (e.g., GDPR) we must meet now?
3. Datastore choice: Preference leaning? (See Section 7 for analysis.)
4. API Key management: Static config vs DB-managed create/disable endpoints?
5. IP Anonymization: Level (full hash, /24 truncation, or store none)?
6. Maximum acceptable collision probability: Are we fine with probabilistic generator + uniqueness check or require deterministic sequence?
7. Domain: Plan to acquire custom domain name later? (Affects link shape.)
8. Read SLA phrasing: Translate "100%" into a realistic numeric SLA (suggest 99.99%). Approved?

## 6. Initial Milestones (proposed)
- M0: Requirements finalized & backlog created.
- M1: Baseline service skeleton + create & redirect endpoints + persistence.
- M2: Observability + basic rate limiting + deployment pipeline.
- M3: Optional features (custom alias, expiration).
- M4: Analytics & reporting.
 
## 7. Persistence Options Analysis (Draft)
Option A: PostgreSQL
	Pros: Strong consistency, sequences/UUID, flexible analytics queries, easy local dev.
	Cons: Higher latency at extreme scale without read replicas; need caching layer for 100:1 read ratio.
Option B: Redis (primary store + persistence)
	Pros: Very low latency reads, simple key-value.
	Cons: Persistence durability risk unless properly configured (AOF), limited rich querying for analytics.
Option C: Redis (cache) + PostgreSQL (source of truth)
	Pros: Balanced durability + speed; cache absorbs read load.
	Cons: Added operational complexity (two systems) initially.
Option D: DynamoDB (future AWS)
	Pros: Managed scaling, predictable performance.
	Cons: Local dev simulation (DynamoDB Local) extra overhead; not needed until cloud deployment.
Option E: Cassandra
	Pros: Horizontal scalability for very high write throughput.
	Cons: Operationally heavy for MVP.

Recommendation MVP: Start with PostgreSQL (durable) + in-memory Caffeine cache (within application). Later add Redis if needed. Smooth migration path to DynamoDB if moving fully serverless.

## 8. ID Generation Strategy
Choices:
1. Random 64-bit -> Base62 encode (collision improbable; check before insert; retry on conflict).
2. Monotonic sequence (DB sequence) -> Base62 (no collisions; reveals ordering/time indirectly unless obfuscated).
3. Hash(longURL) truncated -> Base62 (idempotent; risk collisions; hard to support multiple different links to same destination with different metadata).

Recommendation: Random 64-bit Base62 with collision retry; store canonical record. For custom alias (future), accept user slug if unique.

## 9. Architecture Style (Hexagonal)
Ports: REST controllers (inbound), persistence repository, cache, metrics.
Domain: Entity ShortUrl { id, longUrl, createdAt, createdByApiKey, clickCount (optional), metadata }.
Application Services: ShortenService, RedirectService, AnalyticsService.
Adapters: Spring MVC controllers, JPA repository (or plain JDBC), Cache adapter, Metrics adapter.

## 10. Backlog (Draft Epics)
EPIC: Core Shortening
 - Story: Generate short code
 - Story: Store mapping
 - Story: Redirect endpoint
 - Story: Validation & normalization
EPIC: Security & Access
 - Story: API key validation filter
 - Story: Rate limiting (token bucket per key)
EPIC: Persistence Layer
 - Story: PostgreSQL schema migration (Flyway)
 - Story: Repository implementation
EPIC: Observability
 - Story: Prometheus metrics endpoint
 - Story: Structured logging
EPIC: Caching
 - Story: In-memory cache for short code lookups (LRU / Caffeine)
EPIC: Analytics
 - Story: Capture click event async (increment counter)
 - Story: Expose simple stats endpoint (optional later)
EPIC: Deployment
 - Story: Dockerfile
 - Story: Compose file with Postgres
 - Story: CI pipeline skeleton

## 11. Time Estimate (Rough)
M0 Finalization: 0.5 day
M1 Core (skeleton, endpoints, persistence, cache): 2 days
M2 Observability + rate limit + API keys: 1.5 days
M3 Optional custom alias / TTL (if added): 1 day
M4 Basic analytics collection & stats: 1 day
Hardening, tests, docs: 1 day
Total initial MVP (~ no customs/TTL) ≈ 5 days focused effort.

## 12. Notes on Custom Alias
"Custom alias" means allowing client to submit a preferred short path (e.g., /promo or /myBrand123) instead of a randomly generated code, provided it is not already taken. We can defer if not needed.

## 13. Compliance Suggestions (Initial)
- Avoid storing raw IP; store hashed (SHA-256 + secret salt) to enable unique count without personal data.
- Provide deletion capability (future) to comply with possible data subject requests.
- Log minimal PII; user-agent is generally acceptable but can be truncated.

## 14. Remaining Decisions Needed
- Confirm if custom alias deferred.
- Choose PostgreSQL schema details (see forthcoming design doc) & finalize store choice.
- SLA numeric values acceptance.
- API key storage (DB table vs config file) for MVP.


(We will refine after your answers.)
