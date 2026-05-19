# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 语言偏好

始终使用简体中文与用户交流。代码注释也使用中文。

## Build & Run

```bash
# Build
mvn clean compile

# Package fat JAR
mvn clean package -DskipTests

# Run (default profile: dev, port 8080)
mvn spring-boot:run

# Run with specific profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Tests (uses H2 in-memory)
mvn test
mvn test -Dtest=ClassName
```

## Architecture Overview

**Stack:** Java 17, Spring Boot 3.2.5, MyBatis-Plus 3.5.6, MySQL + Druid, Knife4j API docs

**Layered structure:**
- `controller/` — REST endpoints under `/api/`, wrapped in `Result<T>` unified response
- `service/` — business logic interfaces; `service/impl/` — implementations
- `mapper/` — MyBatis-Plus BaseMapper interfaces
- `entity/` — DB entities (logic-deleted via MyBatis-Plus `deleted` flag)
- `dto/` — rank DTOs and query objects

**Core data flow (hourly refresh):**
1. `RankingRefreshTask` (`@Scheduled`) triggers every hour on the hour
2. `DataRefreshServiceImpl.refresh()` runs asynchronously (`@Async`): calls `SpiderStrategy.fetchLatestData()` → `RankingService.calculateAllRankings()` → records execution status in `t_data_source_record`
3. Ranking algorithm: averages hospital-department scores into hospital ratings → ranks hospitals → ranks departments city-wide → marks "strongest" departments (score ≥ threshold, or top-N per department) → snapshots doctor rankings

**Spider strategy pattern:**
- `spider.type=mock` (default, via `@ConditionalOnProperty(matchIfMissing=true)`) — `MockSpiderStrategy` randomizes scores ±3
- `spider.type=real` — `RealSpiderStrategy` crawls the Fudan hospital ranking source via Jsoup, maps grades → numeric scores, matches crawled hospital names to DB via `HospitalNameMatcher`, blends scores into department records (60% crawled / 40% existing)

**First-boot initialization:**
`MockDataInitializer` (a `CommandLineRunner`) seeds 15 Beijing hospitals, 25 departments, hospital-department score mappings (hardcoded reputation matrix), and ~500+ doctors — but only when `t_hospital` is empty

**API docs:** Swagger UI at `/swagger-ui.html`, OpenAPI at `/v3/api-docs` (Knife4j zh_cn)
