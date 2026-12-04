package io.github.piotrpanawas.battleships.app

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.ByteArrayOutputStream
import java.io.PrintStream
import java.nio.file.Path
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.name
import kotlin.io.path.readLines
import kotlin.io.path.readText

class CliTest {
    private val clock = Clock.fixed(Instant.parse("2026-11-19T19:59:48.680Z"), ZoneOffset.UTC)
    private val stdout = ByteArrayOutputStream()
    private val stderr = ByteArrayOutputStream()

    private fun run(
        directory: Path,
        vararg args: String,
    ) = runCli(args.toList(), directory, clock, PrintStream(stdout), PrintStream(stderr))

    private fun stdoutLines() = stdout.toString().lines().filter { it.isNotEmpty() }

    private fun stderrLines() = stderr.toString().lines().filter { it.isNotEmpty() }

    @Test
    fun `one seeded game writes the game log`(
        @TempDir directory: Path,
    ) {
        val exitCode = run(directory, "--seed", "42")

        assertThat(exitCode).isZero()
        val log = directory.listDirectoryEntries().single()
        assertThat(log.name).matches("""ships-game-\d{8}-\d{6}\.log""").isEqualTo("ships-game-20261119-195948.log")
        val events = log.readLines().map { it.substringAfter(' ').substringBefore(':') }
        assertThat(events.count { it == "place-ship" }).isEqualTo(10)
        assertThat(events.count { it == "game-over" }).isEqualTo(1)
        assertThat(events.count { it == "enemy-ship" }).isEqualTo(10)
        assertThat(log.readText()).doesNotContainIgnoringCase("seed")
        val result =
            log
                .readLines()
                .single { "game-over" in it }
                .substringAfter("result=")
                .substringBefore(' ')
        assertThat(stdoutLines()).containsExactly("Game log: $log", "Result: $result")
        assertThat(stderrLines()).containsExactly("Seed: 42")
    }

    @Test
    fun `the same seed replays the same game`(
        @TempDir first: Path,
        @TempDir second: Path,
    ) {
        run(first, "--seed", "42")
        run(second, "--seed", "42")

        assertThat(second.listDirectoryEntries().single().readText())
            .isEqualTo(first.listDirectoryEntries().single().readText())
    }

    @Test
    fun `an existing game log is not overwritten`(
        @TempDir directory: Path,
    ) {
        run(directory, "--seed", "42")
        val log = directory.listDirectoryEntries().single()
        val firstGame = log.readText()
        stdout.reset()
        stderr.reset()

        val exitCode = run(directory, "--seed", "43")

        assertThat(exitCode).isEqualTo(1)
        assertThat(log.readText()).isEqualTo(firstGame)
        assertThat(stdoutLines()).isEmpty()
        assertThat(stderrLines()).containsExactly("Seed: 43", "Game log already exists: ${log.toAbsolutePath()}")
    }

    @Test
    fun `without --seed the drawn seed is printed`(
        @TempDir directory: Path,
    ) {
        run(directory)

        assertThat(stderrLines().single()).matches("""Seed: -?\d+""")
    }

    @Test
    fun `malformed arguments print the usage and write no game log`(
        @TempDir directory: Path,
    ) {
        val exitCode = run(directory, "--seed", "abc")

        assertThat(exitCode).isEqualTo(2)
        assertThat(directory.listDirectoryEntries()).isEmpty()
        assertThat(stdoutLines()).isEmpty()
        assertThat(stderr.toString()).contains("Usage: [--seed N]")
    }
}
