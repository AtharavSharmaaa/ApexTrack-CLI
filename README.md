# ApexTrack: Terminal-Based Motorsport Championship CLI

## Overview
A console-based Java application (`apextrack.cli`) for managing motorsport constructor teams, drivers, race results, championship standings, multi-threaded race simulation, MySQL 8.0 JDBC persistence, Java Stream analytics, and formatted CLI reports[cite: 1].

## Architecture & Data Flow
`ApexTrack-CLI` follows a layered flow separating console presentation, business orchestration, analytics/formatting, and JDBC database access:

- **CLI Layer (`ConsoleMenuManager`, `DataAndAnalyticsCliView`, `SimulationCliView`):** Handles user prompts, menu routing, input prompts, and readable error messages.
- **Service Layer (`ChampionshipService`):** Validates domain inputs, applies scoring rules (`ScoringRule`), coordinates multi-step race result updates with transaction commit/rollback, and translates `SQLException`s into `ChampionshipException`.
- **Persistence / JDBC Layer (`DatabaseConfig`, `DatabaseInitializer`, `TeamDao`, `DriverDao`, `RaceResultDao`):** Manages MySQL connections (`apextrack_db`), table initialization (`teams`, `drivers`, `race_results`), `PreparedStatement` queries, and `try-with-resources` cleanup.
- **Analytics & Formatting (`ChampionshipAnalyticsService`, `ReportFormatter`):** Uses Java Streams for averages, totals, leader/top-driver selection, and nationality point grouping, paired with formatted CLI output.
- **Simulation & Collections (`RaceSimulationEngine`, `CarTelemetryProducer`, `RaceControlConsumer`, `SharedLeaderboardBuffer`, `PitStopQueueManager`, `StandingsRegistry`, comparators):** Runs producer-consumer lap telemetry simulation and in-memory queue/standings utilities.

## Key Modules (JDBC, Service, Analytics & Reporting)
- `com.apextrack.config.DatabaseConfig` — JDBC connection provider with environment variable support (`APEXTRACK_DB_URL`, `APEXTRACK_DB_USER`, `APEXTRACK_DB_PASSWORD`).
- `com.apextrack.config.DatabaseInitializer` — Initializes `teams`, `drivers`, and `race_results` tables on startup.
- `com.apextrack.dao.TeamDao`, `DriverDao`, `RaceResultDao` — Parameterized SQL CRUD and race-result queries.
- `com.apextrack.service.ChampionshipService` — Transactional race recording and championship service methods.
- `com.apextrack.analytics.ChampionshipAnalyticsService` & `ReportFormatter` — Stream analytics and formatted standings/summary reports.
- `com.apextrack.cli.DataAndAnalyticsCliView` — Sub-menu for standings and analytics summaries.

## Setup & Execution
1. Ensure **JDK** and **MySQL Server** are installed and running, then apply `src/main/resources/schema.sql` (or let `DatabaseInitializer` create the tables in `apextrack_db`)[cite: 1].
2. Place `mysql-connector-j` (MySQL JDBC driver JAR) on your classpath/module path[cite: 1].
3. Set database environment variables if needed:
   - `APEXTRACK_DB_URL` (default: `jdbc:mysql://localhost:3306/apextrack_db?...`)
   - `APEXTRACK_DB_USER` (default: `root`)
   - `APEXTRACK_DB_PASSWORD`
4. Compile and run `com.apextrack.MainApp` from your IDE or terminal[cite: 1].

## Verification & Limitations
- **Verification:** Tested database table initialization, team/driver registration, transactional race result updates (verifying rollback behavior when an ID is missing), standings/analytics views with empty and populated tables, and producer-consumer race simulation.
- **Current Scope & Limitations:** Standalone CSV import/export and file backup log writers are not active in the current JDBC build; console input is synchronous CLI-driven; multi-driver batch race entry is entered one finish result at a time via menu option `3`.