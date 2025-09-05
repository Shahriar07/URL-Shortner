# Conversation Log

## Session Start: 2025-08-29

User initial request:
>I want to create a system which can shorten any long URL with a short URL. We will follow the software development lifecycle (SDLC)... (truncated for brevity, full text retained in system memory at time of logging.)

Assistant acknowledged and initialized project scaffold.

---
## 2025-08-29 Update

User provided answers to clarification questions:
1. Language/Framework: Spring Boot (Java)
2. Deployment (initial): Localhost on laptop; later Docker/Kubernetes; eventual AWS.
3. Custom Alias: Asked for clarification.
4. TTL: No TTL desired (understood as lifetime after which short URL reusable); open to correction if misunderstanding.
5. Analytics: Track click, IP, metadata.
6. Scale: 1000 new shorten requests per minute (≈16.7 rps write). Read:Write ratio 100:1 ⇒ ~1670 rps reads expected.
7. Domain: Local only initially; future custom domain on AWS.
8. Security: API key, rate limiting, caching for frequent lookups.
9. Compliance: Requested suggestions.
10. Persistence: To be discussed for suitability.
11. Availability: Writes may have some downtime; reads must be 100% (practical high-availability target needed).
12. Budget: Open to suggestions.
13. Infra-as-Code: Later.
14. Observability: Prometheus / Grafana.
15. Architecture Style: Hexagonal.
16. Bulk shortening: Not needed in MVP.

Next: Assistant to refine requirements v1.0, propose persistence & architecture, define backlog & timeline, and clarify remaining open questions.

---
## 2025-08-29 Decisions Locked
User confirmed:
- Include custom alias in MVP.
- Accept PostgreSQL + in-app Caffeine cache.
- API Key config: static list in config file.
- Random 64-bit Base62 IDs.
- SLA read 99.99%, write 99%.
- Hashed IP analytics.
- No extra compliance regions now.

Proceeding to system & component design and code scaffolding.
---
## 2025-08-29 Build Tool Update
Added Gradle build (`build.gradle`) with Undertow server; keeping pom.xml temporarily (can remove later).
---
## 2025-08-29 Implementation Progress
- Added rate limiter, global exception handler, rate limiting filter, metrics integration, docker-compose with PostgreSQL, removed pom.xml.
- Gradle wrapper jar still missing (stub only) so build/tests pending.
---
## 2025-08-29 Java Version Adjustment
Downgraded Java toolchain from 21 to 17 for local build compatibility.
---
## 2025-08-29 Runtime Setup
Added H2 in-memory dev profile (application-dev.yml) for running without Docker.
---

## Development Workflow Guidelines

### Conversation Logging Protocol
- **All user requests and implementation steps are logged** in this `conversation-log.md` file
- **Purpose**: Maintain complete project history and decision trail for future team members
- **Format**: Date-stamped entries with context, decisions made, and implementation outcomes
- **Frequency**: Log major implementation milestones, architectural decisions, and user requirement changes

### Git Commit & Push Strategy
- **Commit Frequency**: After each successful implementation step or logical unit of work
- **Minimum Frequency**: At least once daily when any changes are performed
- **Commit Message Format**: Follow conventional commits pattern:
  - `feat:` for new features
  - `fix:` for bug fixes  
  - `chore:` for maintenance tasks
  - `docs:` for documentation updates
  - `refactor:` for code restructuring
- **Push Policy**: Push commits to remote repository (`origin/main`) at end of each work session
- **Branch Strategy**: Currently using `main` branch for development; consider feature branches for larger changes

### New Workstation Setup Instructions
1. **Clone Repository**: `git clone https://github.com/Shahriar07/URL-Shortner.git`
2. **Read Documentation**: Start with `docs/requirements.md`, `docs/design-system.md`, and this conversation log
3. **Environment Setup**: 
   - Install Java 17+ and Gradle 8.11+
   - For local development: Use H2 profile (`--spring.profiles.active=dev`)
   - For production: Configure PostgreSQL and use prod profile
4. **Build & Test**: Run `./gradlew clean build` to verify setup
5. **Continue Logging**: Add new entries to this conversation log as development progresses

### Project State Tracking
- **Current Phase**: Implementation with logging, error handling, and configuration management
- **Last Major Milestone**: Added centralized error codes, logging framework, and multi-environment configuration
- **Next Steps**: Complete error response standardization, integration testing, and production deployment preparation

---
