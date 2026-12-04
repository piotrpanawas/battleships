package io.github.piotrpanawas.battleships.app

import io.github.piotrpanawas.battleships.bot.PanawasBot
import io.github.piotrpanawas.battleships.engine.Game
import io.github.piotrpanawas.battleships.engine.GameListener
import io.github.piotrpanawas.battleships.engine.GameResult
import java.io.PrintStream
import java.nio.file.FileAlreadyExistsException
import java.nio.file.Path
import java.nio.file.StandardOpenOption
import java.time.Clock
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.io.path.bufferedWriter
import kotlin.random.Random
import kotlin.system.exitProcess

private const val GAME_LOG_EXISTS_ERROR = 1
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
 * The seed goes to [stderr]; the game log path and player 1's result go to [stdout]. An existing game log
 * is never overwritten: no game is played then.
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
    return playAndReport(GameRandoms.from(seed), clock, gameLog, stdout, stderr)
}

private fun playAndReport(
    randoms: GameRandoms,
    clock: Clock,
    gameLog: Path,
    stdout: PrintStream,
    stderr: PrintStream,
): Int =
    try {
        val result = playGame(randoms, clock, gameLog, DiagnosticsPrinter(stderr))
        stdout.println("Game log: ${gameLog.toAbsolutePath()}")
        stdout.println("Result: ${describeForPlayer1(result)}")
        0
    } catch (_: FileAlreadyExistsException) {
        stderr.println("Game log already exists: ${gameLog.toAbsolutePath()}")
        GAME_LOG_EXISTS_ERROR
    }

private fun playGame(
    randoms: GameRandoms,
    clock: Clock,
    gameLog: Path,
    diagnostics: GameListener,
): GameResult =
    gameLog.bufferedWriter(options = arrayOf(StandardOpenOption.CREATE_NEW)).use { out ->
        Game(
            player1 = PanawasBot(randoms.player1),
            player2 = PanawasBot(randoms.player2),
            random = randoms.engine,
            clock = clock,
            listener = bothOf(GameLogWriter(out, clock), diagnostics),
        ).play()
    }

/** Passes every event to [first] and then to [second]. */
private fun bothOf(
    first: GameListener,
    second: GameListener,
) = GameListener { event ->
    first.onEvent(event)
    second.onEvent(event)
}
