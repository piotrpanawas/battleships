# Battleships

A Battleships game engine and a competitive bot written in Kotlin.

## Requirements

- JDK 25 (the Gradle toolchain downloads it automatically if it is missing)

## Build and test

```bash
./gradlew build
```

`build` compiles all modules and runs the tests, static analysis (detekt), formatting checks (ktlint via Spotless) and coverage verification (Kover).

| Task | Purpose |
| --- | --- |
| `./gradlew test` | Run all tests |
| `./gradlew :bot:test --tests '<fully.qualified.TestClass>'` | Run a single test class |
| `./gradlew spotlessApply` | Reformat the code |
| `./gradlew koverHtmlReport` | Aggregated coverage report in `build/reports/kover/html` |

## Modules

| Module | Responsibility |
| --- | --- |
| `tournament-api` | Tournament contract (`jd.mg.ships.tournament.api`), kept identical to the provided `Bot.kt` |
| `bot` | The competition bot; depends only on `tournament-api` and the Kotlin stdlib |
| `engine` | Game rules, fleet validation and the turn loop |
| `app` | Command-line runner that plays one game and writes the game log |
