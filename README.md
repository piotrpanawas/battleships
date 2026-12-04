# Battleships

A Battleships game engine and a competitive bot written in Kotlin.

## Requirements

- JDK 25 (the Gradle toolchain downloads it automatically if it is missing)

## Run

```bash
./gradlew :app:run                      # random seed
./gradlew :app:run --args='--seed 42'   # fixed seed
```

One run plays one game: bot against bot.

- The game log `ships-game-yyyyMMdd-HHmmss.log` goes to the repository root. It shows the game from the side of player 1.
- The seed goes to stderr.
- The log path and the result go to stdout.

## Copy the bot

Class name: `io.github.piotrpanawas.battleships.bot.PanawasBot`

It has a public constructor with no arguments.

Copy these files from `bot/src/main/kotlin/io/github/piotrpanawas/battleships/bot/`:

- `PanawasBot.kt`
- `FleetPlanner.kt`
- `BoardGeometry.kt`

Keep the three files in one module, because they share `internal` declarations. They need only the tournament contract (`Bot.kt`) and the Kotlin stdlib. The build fails if the `bot` module gets another dependency.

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
