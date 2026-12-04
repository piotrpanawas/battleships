package io.github.piotrpanawas.battleships.app

import io.github.piotrpanawas.battleships.bot.PanawasBot
import io.github.piotrpanawas.battleships.engine.Game
import io.github.piotrpanawas.battleships.engine.GameResult
import java.io.PrintStream
import java.nio.file.Path
import java.time.Clock
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.io.path.bufferedWriter
import kotlin.random.Random
import kotlin.system.exitProcess

private const val USAGE_ERROR = 2

private val FILE_NAME_FORMAT = DateTimeFormatter.ofPattern("'ships-game-'yyyyMMdd-HHmmss'.log'")

/** Plays one game of the competition bot against itself in the working directory. */
fun main(args: Array<String>) {
    val exitCode = runCli(args.toList(), Path.of(""), Clock.systemDefaultZone(), System.out, System.err)
    if (exitCode != 0) exitProcess(exitCode)
}

/**
 * Parses [args], plays one game and writes its game log into [directory]. Returns the exit code.
 *
 * The seed goes to [stderr]; the game log path and player 1's result go to [stdout].
 */
fun runCli(
    args: List<String>,
    directory: Path,
    clock: Clock,
    stdout: PrintStream,
    stderr: PrintStream,
): Int {
    val seed =
        try {
            parseSeed(args) { Random.nextLong() }
        } catch (e: IllegalArgumentException) {
            stderr.println(e.message)
            stderr.println("Usage: [--seed N]")
            return USAGE_ERROR
        }
    // Printed before the game, so that a crashed game can be replayed.
    stderr.println("Seed: $seed")

    val gameLog = directory.resolve(LocalDateTime.now(clock).format(FILE_NAME_FORMAT))
    val result = playGame(GameRandoms.from(seed), clock, gameLog)

    stdout.println("Game log: ${gameLog.toAbsolutePath()}")
    stdout.println("Result: ${describeForPlayer1(result)}")
    return 0
}

private fun playGame(
    randoms: GameRandoms,
    clock: Clock,
    gameLog: Path,
): GameResult =
    gameLog.bufferedWriter().use { out ->
        Game(
            player1 = PanawasBot(randoms.player1),
            player2 = PanawasBot(randoms.player2),
            random = randoms.engine,
            clock = clock,
            listener = GameLogWriter(out, clock),
        ).play()
    }
