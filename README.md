# Legacy Java Migration — Spring Boot 2.7 / Java 8 → Spring Boot 3.3 / Java 21

[![CI](https://github.com/Micky90-sys/java-migration-demo/actions/workflows/ci.yml/badge.svg)](https://github.com/Micky90-sys/java-migration-demo/actions/workflows/ci.yml)

**Watch the walkthrough (2:44)** — the before/after code, the migration method and the quality gates behind this project.

[![Walkthrough video](https://img.youtube.com/vi/yTuwQ2wYHQs/hqdefault.jpg)](https://www.youtube.com/watch?v=yTuwQ2wYHQs)

A working, end-to-end demonstration of a legacy Spring Boot migration: the
same orders/inventory REST API implemented twice — once as a typical
Java 8 / Spring Boot 2.7 application, once migrated to Java 21 /
Spring Boot 3.3 — with the full migration write-up in
[MIGRATION.md](MIGRATION.md).

## Why this migration matters for your business

- **Spring Boot 2.7 is out of open-source support** (ended November 2023) and
  Java 8 public updates from Oracle ended years ago. Every month on the old
  stack is a month of unpatched framework vulnerabilities.
- **Jakarta is not optional.** Spring Boot 3 requires the `jakarta.*`
  namespace; libraries, app servers and cloud tooling have all moved. Staying
  on `javax.*` means being frozen out of current dependency versions.
- **Java 21 is the current LTS** with records, pattern matching, text blocks
  and virtual threads — less boilerplate to maintain, and cheap concurrency
  for I/O-bound services.
- **Hiring and hosting follow the platform.** Current Spring, current Java
  and current cloud images are what new developers and managed platforms
  expect.

## Approach (how I run migrations for clients)

1. **Green baseline first** — the legacy test suite must pass on the legacy
   stack before anything changes.
2. **Automate the mechanical 80%** with OpenRewrite (recipe in
   [`rewrite.yml`](rewrite.yml)): version bumps, `javax` → `jakarta`,
   deprecated API replacements.
3. **Modernise by hand the 20% tools can't** — records for DTOs, RFC 9457
   `ProblemDetail` errors, `java.time`, virtual threads where they fit.
4. **Verify against the contract** — same routes, same status codes, same
   business rules; every intentional contract change documented, none shipped
   silently.

## The application

Orders/inventory API, identical in both versions:

| Endpoint | Description |
|---|---|
| `POST /api/products` | Create a product (validated) |
| `GET /api/products` | List products |
| `GET /api/products/{id}` | Get one product (404 if unknown) |
| `POST /api/orders` | Place an order — decrements stock, 409 if insufficient |
| `GET /api/orders` | List orders |

Storage is in-memory in both versions, on purpose: it keeps the migration
diff focused on the platform change.

## Run it

Prerequisites: JDK 8 + Maven for `before/`, JDK 21 + Maven for `after/`.

```bash
# Legacy version (Java 8, Spring Boot 2.7) — http://localhost:8081
cd before
mvn spring-boot:run

# Migrated version (Java 21, Spring Boot 3.3) — http://localhost:8082
cd after
mvn spring-boot:run
```

Example:

```bash
curl -X POST localhost:8082/api/products \
  -H 'Content-Type: application/json' \
  -d '{"sku":"WIDGET-1","name":"Widget","quantityOnHand":10,"unitPrice":12.50}'

curl -X POST localhost:8082/api/orders \
  -H 'Content-Type: application/json' \
  -d '{"productId":1,"quantity":3}'
```

## Test results (verified in this environment)

Toolchain used: Eclipse Temurin JDK 8 (1.8.0_514) and JDK 21 (21.0.13.1),
Apache Maven 3.9.9.

```text
before/  (Spring Boot 2.7.18, JDK 8)
  OrderServiceTest   Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
  OrdersApiTest      Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
  BUILD SUCCESS — 7/7 tests passing

after/   (Spring Boot 3.3.5, JDK 21)
  OrderServiceTest   Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
  OrdersApiTest      Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
  BUILD SUCCESS — 7/7 tests passing
```

Run them yourself:

```bash
cd before && mvn test   # on JDK 8
cd after  && mvn test   # on JDK 21
```

## Repository layout

```text
before/        Legacy app — Spring Boot 2.7, Java 8 style, javax.*, java.util.Date
after/         Migrated app — Spring Boot 3.3, Java 21, jakarta.*, records, ProblemDetail
rewrite.yml    OpenRewrite composite recipe used for the mechanical upgrade
MIGRATION.md   Step-by-step write-up: what changed, why, and how it was verified
```

## Working together

This demo is part of a freelance practice specialising in backend work for
fintech and B2B SaaS: Python (FastAPI, data pipelines, LLM/RAG integration)
and Java/Spring Boot, including legacy migrations of exactly this kind.
Async-first, written communication, fixed-scope first ticket — delivery and
tests you can run yourself, not promises.
