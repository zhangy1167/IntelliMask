<!--
  Sync Impact Report
  ==================
  Version change: N/A → 1.0.0
  Modified principles: N/A (initial creation)
  Added sections:
    - Core Principles (5 principles)
    - Technology Constraints
    - Development Workflow
    - Governance
  Removed sections: N/A
  Templates requiring updates:
    - .specify/templates/plan-template.md ✅ compatible (no changes needed)
    - .specify/templates/spec-template.md ✅ compatible (no changes needed)
    - .specify/templates/tasks-template.md ✅ compatible (no changes needed)
  Follow-up TODOs: None
-->

# IntelliMask Constitution

## Core Principles

### I. Data Security First

Every feature in IntelliMask MUST prioritize data security and privacy
protection. Sensitive data MUST NEVER be logged, exposed in error messages,
or transmitted without proper desensitization. All desensitization algorithms
MUST be reversible only by design (e.g., hash is intentionally irreversible).
Original data MUST NOT persist beyond the processing lifecycle.

**Rationale**: IntelliMask is a data desensitization system — any security
breach in the tool itself would undermine its entire purpose and violate
compliance requirements.

### II. Strategy Pattern for Algorithms

All desensitization algorithms MUST implement the `MaskStrategy` interface
and be registered as Spring components. New algorithms MUST NOT modify
existing algorithm implementations. The engine dispatches by strategy type
string — algorithm selection MUST remain decoupled from rule definitions.

**Rationale**: The strategy pattern ensures algorithms can be added, removed,
or modified independently without affecting the rule engine or other
algorithms. This is critical for extensibility and maintainability.

### III. Rule-Driven Recognition

Sensitive data recognition MUST be governed by configurable regex rules
stored in the database. Rules MUST support enable/disable toggling and
custom regex patterns. The recognition engine MUST process text against
all enabled rules and report every match — no short-circuit on first match.

**Rationale**: Hard-coded recognition logic would require code changes for
every new sensitive data type. Database-driven rules enable runtime
configuration without redeployment.

### IV. UTF-8 Encoding Everywhere

All source files, build configurations, HTTP responses, and database
connections MUST use UTF-8 encoding. Chinese characters in Java source
code MUST use Unicode escape sequences (e.g., `\u624b\u673a`) to prevent
encoding corruption on Windows systems. Maven properties MUST declare
`project.build.sourceEncoding=UTF-8`.

**Rationale**: The project handles Chinese sensitive data (names, addresses,
IDs). Encoding issues cause garbled output that breaks desensitization
accuracy and user experience.

### V. Zero-Config Startup

The application MUST start with zero manual setup: H2 in-memory database
with auto-DDL, built-in rule initialization via `DataInitializer`, and
no external service dependencies. Schema creation MUST happen via
`schema.sql` on startup. Default rules MUST be seeded automatically.

**Rationale**: Reduces onboarding friction and ensures consistent
development environments. The system should be demonstrable within
seconds of cloning the repository.

## Technology Constraints

- **Backend**: Java 8 + Spring Boot 2.7.x + MyBatis-Plus 3.5.x
- **Frontend**: Vue 3.x + Vite 4.x + Element Plus 2.x
- **Database**: H2 in-memory (MODE=MySQL), no external RDBMS required
- **Build**: Maven for backend, npm for frontend
- **File Processing**: Apache POI 5.x for Excel (XLS/XLSX), built-in
  parsers for TXT/JSON/CSV
- **Utility**: Hutool 5.x for crypto, string, and general utilities
- **Architecture**: Front-end/back-end separation with REST API;
  Vite dev proxy for CORS during development

## Development Workflow

1. **Branch**: Feature branches with descriptive names (e.g.,
   `001-excel-support`)
2. **Build Verification**: Run `mvn clean compile` before committing
   backend changes; run `npm run build` before committing frontend changes
3. **Encoding Check**: Any Java file containing Chinese characters MUST
   use Unicode escape sequences — no raw CJK characters in `.java` files
4. **API Contract**: Backend REST APIs MUST return unified `R<T>` response
   format with `code`, `msg`, and `data` fields
5. **Frontend Proxy**: Frontend dev server proxies `/api` to backend
   `localhost:8080` — no direct CORS configuration needed in production
6. **Database Changes**: Schema changes go in `schema.sql`; data seeding
   goes in `DataInitializer.java` — never require manual SQL execution

## Governance

This constitution is the authoritative source for project principles and
constraints. All code reviews, design decisions, and feature proposals
MUST be validated against these principles.

**Amendment Procedure**: Amendments require documentation of the change,
rationale, and impact assessment. Version MUST be incremented per
semantic versioning rules.

**Compliance Review**: Every pull request MUST verify compliance with
Core Principles I (Data Security) and IV (UTF-8 Encoding) as mandatory
checks. Principle violations MUST be resolved before merge.

**Version**: 1.0.0 | **Ratified**: 2026-05-05 | **Last Amended**: 2026-05-05
