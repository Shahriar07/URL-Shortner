# Requirements (Draft v0.1)

## 1. Goal
Provide a reliable, low-latency URL shortening service that maps long original URLs to compact short aliases and redirects users when accessed.

## 2. Core Functional Requirements (to validate with user)
1. Create Short URL: Given a valid long URL, return a short URL.
2. Redirect: Accessing the short URL issues HTTP redirect (301/302) to original URL.
3. Custom Alias (optional): Allow user-specified alias if available.
4. Expiration (optional): Support TTL / expiration date per link.
5. Analytics (optional phase): Count total clicks, basic metadata (timestamp, IP hash, user-agent, geo approx).
6. Bulk Operations (nice-to-have): Batch shorten multiple URLs.
7. API + (optional) minimal web UI.
8. Rate Limiting: Prevent abuse.
9. Validation: Reject malformed or disallowed URLs (blacklist domains, protocols).
10. Authentication (phase 2): API keys / OAuth for advanced features.

## 3. Non-Functional Requirements (draft)
- Latency: < 50ms p95 lookup (in-region) for redirect.
- Availability: Target 99.9% initial; scalable to 99.99% with multi-AZ.
- Consistency: Strong consistency for creation; eventual consistency acceptable for analytics counters.
- Scalability: Support initial 100K links, scale to 100M links & 1K req/sec (reads heavy) within 12 months.
- Security: Input sanitization, HTTPS, minimal data retention for privacy.
- Observability: Structured logs, metrics (QPS, latency, errors), traces (optional early or later).
- Cost: Optimize storage cost per link; evaluate base62 ID length vs collision risk.

## 4. Constraints / Assumptions (to confirm)
- No need for user accounts in MVP (unless custom alias / analytics require).
- Deployment target: (TBD) e.g., AWS (Lambda + DynamoDB) OR containerized (Kubernetes) OR simple VM for MVP.
- Programming language: (TBD) Suggest Node.js / TypeScript or Go or Python. (Need user preference.)
- Persistence: Key-Value store ideal (e.g., DynamoDB, Redis persistent, PostgreSQL). Need to choose based on infra comfort.

## 5. Open Questions
1. Tech stack language preference?
2. Hosting environment preference (cloud provider)?
3. Need for custom aliases in MVP?
4. Need for expiration feature in MVP?
5. Need for analytics in MVP or defer?
6. Expected initial traffic (daily shorten requests, redirect requests)?
7. Any compliance/privacy constraints (GDPR, etc.)?
8. Desired authentication in MVP?
9. Vanity domain vs path-based short codes (e.g., https://sho.rt/abc123)? Do you own a domain?
10. Maximum acceptable collision probability; willingness to use hash vs random vs sequence + base encoding.

## 6. Initial Milestones (proposed)
- M0: Requirements finalized & backlog created.
- M1: Baseline service skeleton + create & redirect endpoints + persistence.
- M2: Observability + basic rate limiting + deployment pipeline.
- M3: Optional features (custom alias, expiration).
- M4: Analytics & reporting.

(We will refine after your answers.)
