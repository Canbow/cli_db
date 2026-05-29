# CLI Database Backup Utility Documentation

## Project Overview
This repository is a prototype Spring Boot 3.x CLI application written in Java 21. It provides a modular foundation for database backup orchestration, with layered architecture, dependency injection, domain modeling, and extension points for storage and database-specific backup strategies.

The project is built for recruiter-facing demos and emphasizes maintainability, testability, and clean architecture.

## Architecture
The code is organized by package and responsibility:

- `com.example.backup.model`
  - Domain objects and enums representing backup inputs and results.
- `com.example.backup.strategy`
  - Strategy pattern for database-specific backup behavior, with a factory to select implementations.
- `com.example.backup.storage`
  - Storage abstraction for backup artifact persistence.
- `com.example.backup.cli`
  - Spring Shell command layer that exposes a CLI entrypoint.
- `com.example.backup.config`
  - Typed configuration and async task executor setup.
- `com.example.backup.metrics`
  - Micrometer instrumentation for backup metrics.
- `com.example.backup.status`
  - Runtime status tracking for the latest backup.
- `com.example.backup.util`
  - Shared utility helpers, like retry logic.

## Design Patterns Used

- **Builder pattern**
  - `BackupRequest` is constructed with a fluent builder to enforce required fields and make request creation readable.
- **Strategy pattern**
  - `BackupStrategy` defines a contract for backup implementations.
  - `PostgresBackupStrategy` and `MySqlBackupStrategy` are concrete strategy implementations.
- **Factory pattern**
  - `BackupStrategyFactory` chooses the correct strategy based on `DbType`.
- **Dependency Injection**
  - Spring Boot manages wiring using constructor injection for all application components.
- **Interface-driven design**
  - `StorageService` abstracts storage so different implementations can be swapped with minimal changes.

## Component Breakdown

### `BackupRequest`
- Package: `model`
- Pattern: Builder
- Purpose: Encapsulates all backup parameters such as database type, connection details, compression, and storage destination.
- Why it matters: Centralizes input validation and prevents command-layer parameter sprawl.

### `BackupResult`
- Package: `model`
- Implementation: Java record
- Purpose: Represents the result of a backup workflow, including status, execution time, and file path.

### `DbType` and `StorageDestination`
- Package: `model`
- Role: Enumerations for database type and storage target.
- Why it matters: Makes the domain explicit and prevents invalid string values.

### `BackupStrategy`
- Package: `strategy`
- Role: Defines a single method `execute(BackupRequest request)`.
- Value: Allows separate backup logic for each supported DB product.

### `PostgresBackupStrategy` / `MySqlBackupStrategy`
- Package: `strategy`
- Role: Concrete strategies for specific database types.
- Note: Currently stub implementations return a dummy `BackupResult`; real dump logic is the next extension.

### `BackupStrategyFactory`
- Package: `strategy`
- Role: Injects all available strategies and selects the correct one by database type.
- Value: Keeps CLI code clean and makes new DB support easy to add.

### `StorageService`
- Package: `storage`
- Role: Interface abstraction for storing backup artifacts.
- Value: Separates storage behavior from backup generation.

### `S3StorageService`
- Package: `storage`
- Features: AWS S3 upload using `S3Client`, retry logic, async execution, status tracking.
- Value: Demonstrates how storage can be implemented as pluggable infrastructure.

### `LocalStorageService`
- Package: `storage`
- Role: Copy backup files to a local disk path.
- Value: Good fallback for local development or CI demonstrations.

### `BackupCommand`
- Package: `cli`
- Role: Spring Shell entrypoint annotated with `@ShellComponent` and `@ShellMethod`.
- Behavior: Builds a `BackupRequest`, chooses a strategy, executes backup, uploads the file, records status, and emits metrics.
- Why it matters: Provides the user-facing interface for the CLI and ties all modules together.

### `BackupProperties`
- Package: `config`
- Role: Typed configuration bound from `application.yml`.
- Value: Keeps configuration centralized, typed, and easy to validate.

### `AsyncConfig`
- Package: `config`
- Role: Defines a named `TaskExecutor` for async upload tasks.
- Why it matters: Prevents long-running uploads from blocking the CLI.

### `MetricsService`
- Package: `metrics`
- Role: Emits Micrometer counters and timers for backup runs.
- Value: Adds observability so you can monitor success/failure and durations.

### `BackupStatusService`
- Package: `status`
- Role: Tracks the latest backup status in memory.
- Value: Useful for runtime visibility and future health checks.

### `RetryUtil`
- Package: `util`
- Role: Provides retry logic for transient storage failures.
- Value: Improves robustness without coupling retry behavior to service logic.

## Execution Flow

1. User runs `start-backup` via Spring Shell.
2. `BackupCommand` parses arguments and builds `BackupRequest`.
3. `BackupCommand` asks `BackupStrategyFactory` for the correct `BackupStrategy`.
4. Strategy executes backup logic and returns `BackupResult`.
5. `BackupCommand` invokes `StorageService.upload(...)` to persist the backup.
6. `BackupCommand` records backup status and metrics.

## GitHub Actions CI
- Workflow: `.github/workflows/ci.yml`
- Action: sets up JDK 21 and runs `mvn -B -DskipTests=false test`
- Test reporter: publishes JUnit results with annotations for failed tests.

## How to Run

```bash
mvn spring-boot:run
```

Then run the shell command:

```bash
start-backup --dbType POSTGRES --host 127.0.0.1 --port 5432 --username user --password pass --databaseName db --compress false --storageDestination LOCAL
```

## Interview Talking Points
- I used **domain-driven design** by modeling backup requests, results, and enums.
- I used the **strategy pattern** so new DB engines can be added without changing orchestration code.
- I used **interface-driven storage** so the app can store backups to local disk or S3 interchangeably.
- I included **Spring Boot dependency injection** and **async execution** to keep the CLI responsive.
- I added **Micrometer + Actuator** for observability and a GitHub Actions pipeline for CI.
- The current repository is a working prototype; actual database dump logic is isolated to strategy classes.

## What to Say in an Interview
- Explain this is a prototype that shows architecture, not complete dump logic.
- Focus on how the code is structured to be extensible, testable, and production-ready.
- Describe how you can add a new DB type by creating a new `BackupStrategy` and wiring it into the factory.
- Mention the separation between command orchestration, domain model, strategy execution, and storage.
