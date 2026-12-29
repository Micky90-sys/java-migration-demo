# Migration Write-Up — Spring Boot 2.7 / Java 8 → Spring Boot 3.3 / Java 21

This document describes exactly how the `before/` application was migrated to
`after/`. Both versions implement the same orders/inventory REST API with the
same behaviour and the same test coverage (7 tests each), so the diff between
them is purely the migration.

## Step by step

### 1. Build baseline (before touching anything)
- Ran the legacy test suite on its original stack (Temurin JDK 8, Maven 3.9.9):
  **7 tests, all passing.** A green baseline on the old stack is what makes the
  migration verifiable instead of hopeful.

### 2. Mechanical upgrade with OpenRewrite
- Applied the composite recipe in `rewrite.yml`
  (`com.example.migration.MigrateOrdersApp`), which bundles:
  - `org.openrewrite.java.spring.boot3.UpgradeSpringBoot_3_3` — Spring Boot
    2.7 → 3.3, including the `javax.*` → `jakarta.*` namespace migration and
    the Spring Framework 6 baseline.
  - `org.openrewrite.java.migrate.UpgradeToJava21` — Java version bump and
    Java 21 API migrations.
- Command:
  ```bash
  cd before
  mvn rewrite:run -Drewrite.activeRecipes=com.example.migration.MigrateOrdersApp
  ```
  (Plugin and recipe dependencies are declared in `after/pom.xml` as the
  reference configuration.)
- This automates the repetitive ~80%: POM versions, namespace changes,
  deprecated API replacements. It does **not** modernise design — that is
  step 4, done by hand.
- **Verified in this repo:** the recipe was actually executed against a copy
  of `before/` (Maven, JDK 21, 29 Dec 2026): build success, the POM was
  upgraded to Spring Boot 3.3.13 and `<java.version>21</java.version>`, and
  the `javax.validation` imports were rewritten to `jakarta.validation`.
  The `after/` code in this repo is the hand-finished result of that process
  (pinned to Spring Boot 3.3.5).

### 3. Platform changes (Spring Boot 2.7 → 3.3, Java 8 → 21)
| Area | Before | After |
|---|---|---|
| JDK | Java 8 (`<java.version>1.8</java.version>`) | Java 21 |
| Spring Boot | 2.7.18 | 3.3.5 |
| Validation namespace | `javax.validation.*` | `jakarta.validation.*` |
| Servlet/annotations namespace | `javax.*` | `jakarta.*` |
| Error responses | Hand-built `Map` + `SimpleDateFormat` | RFC 9457 `ProblemDetail` (built into Spring Framework 6) |
| Threading | Platform threads only | Virtual threads enabled: `spring.threads.virtual.enabled=true` |
| Dates | `java.util.Date` | `java.time.Instant` |

### 4. Manual code modernisation (the part tools don't do)
- **DTOs → records.** `CreateProductRequest` / `CreateOrderRequest` were
  mutable POJOs with hand-written getters/setters; they are now records with
  validation annotations on the components.
- **Immutable domain where possible.** `Order` is now a record with an
  `OrderStatus` enum replacing the `STATUS_CONFIRMED` String constant.
  `Product` stays a class (stock is mutable aggregate state) but uses
  `Instant`, accessor-style methods, and `String.formatted` instead of a
  hand-built `StringBuilder` `toString`.
- **Repository.** `synchronized` `HashMap` blocks replaced by
  `ConcurrentHashMap`; `findAll()` returns `List.copyOf(...)` instead of a
  defensive `new ArrayList<>(...)`.
- **Service layer.** `Optional.isPresent()` / `.get()` replaced by
  `orElseThrow(...)`; `var`, text blocks, a switch expression, and
  `Stream.toList()` used where they make the code shorter *and* clearer.
- **Controllers.** `ResponseEntity` wrapping replaced by direct return values
  + `@ResponseStatus` where the status was the only reason for the wrapper.
- **Errors.** `GlobalExceptionHandler` now returns `ProblemDetail`
  (`title` / `detail` / `status`), the standard Spring Boot 3 error format —
  clients get a documented, machine-readable contract instead of a custom map.

### 5. Verification
- `after/` built and tested on Temurin JDK 21:
  **7 tests, all passing** (same scenarios as the legacy suite: order flow,
  stock decrement, insufficient stock → 409, validation → 400, unknown
  product → 404).
- API contract checked endpoint by endpoint against `before/`: same routes,
  same status codes, same business rules. The only intentional contract
  change is the error body format (custom map → `ProblemDetail`), which is
  called out here rather than shipped silently.

## Before / after at a glance

| | Before | After |
|---|---|---|
| Runtime | Java 8 (EOL, no records/virtual threads) | Java 21 LTS |
| Framework | Spring Boot 2.7.18 (OSS support ended Nov 2023) | Spring Boot 3.3.5 |
| Namespace | `javax.*` | `jakarta.*` |
| DTO style | Mutable POJOs, ~60 lines of boilerplate each | Records, ~10 lines each |
| Error format | Custom map | RFC 9457 `ProblemDetail` |
| Concurrency | `synchronized` maps, platform threads | `ConcurrentHashMap`, virtual threads for web requests |
| Test result (this repo, verified) | 7/7 passing on JDK 8 | 7/7 passing on JDK 21 |

## What this demo deliberately does not do
- No database: storage is in-memory in both versions, so the migration diff
  stays focused. Swapping in JPA/H2 is identical work in both stacks.
- No security layer: adding Spring Security is the same conceptual step in
  both versions and would obscure the migration diff.
- No performance claims: no benchmark is published because none was run
  under controlled conditions. Virtual threads help I/O-bound throughput;
  whether they help *your* workload is measured on your workload, not
  asserted here.
