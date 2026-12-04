# Battleships

A Battleships game engine and a competitive bot written in Kotlin.

## Requirements

- JDK 17 or later to start Gradle
- The build uses JDK 25. Gradle downloads it if it is missing.

## Run

```bash
./gradlew :app:run                      # random seed
./gradlew :app:run --args='--seed 42'   # fixed seed
```

One run plays one game: bot against bot.

- The game log `ships-game-yyyyMMdd-HHmmss.log` goes to the repository root. It shows the game from the side of player 1.
- The seed goes to stderr. Use it with `--seed` to replay the game.
- Rejected moves and the reason for a forfeit also go to stderr, not to the game log.
- The log path and the result of player 1 go to stdout.
- The program does not overwrite a game log. A second run in the same second stops with an error.

## Copy the bot

Class name: `io.github.piotrpanawas.battleships.bot.PanawasBot`

It has a public constructor with no arguments.

Copy these files from `bot/src/main/kotlin/io/github/piotrpanawas/battleships/bot/`:

- `PanawasBot.kt`
- `FleetPlanner.kt`
- `ShotPlanner.kt`
- `BoardGeometry.kt`

Keep these files in one module, because they share `internal` declarations. They need only the tournament contract (`Bot.kt`) and the Kotlin stdlib. The build fails if the `bot` module gets another dependency.

## Bot strategy

- Placement: a random valid fleet.
- Shots: a probability density map. The bot shoots the position that the most possible ship placements cover. Placements that cover hits have more weight.

## Move limits

- A move is a call of `placeShip` or `chooseShot`.
- A move is invalid if it breaks the rules or if the bot throws an exception or an error. The same player tries again.
- Three invalid moves in a row lose the game.
- A move that takes more than 500 ms loses the game. The engine measures the time after the bot returns, so a bot that never returns stops the program ([ADR](docs/adr/20261204_120100_move-time-limit-measured-after-return.md)).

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
| `engine` | Game rules, placement validation, move limits and the turn loop |
| `app` | Command-line runner that plays one game and writes the game log |
