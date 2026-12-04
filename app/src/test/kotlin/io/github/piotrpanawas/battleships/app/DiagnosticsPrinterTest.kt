package io.github.piotrpanawas.battleships.app

import io.github.piotrpanawas.battleships.engine.GameEvent
import io.github.piotrpanawas.battleships.engine.Player
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.io.ByteArrayOutputStream
import java.io.PrintStream
import java.time.Clock

class DiagnosticsPrinterTest {
    private val events =
        listOf(
            GameEvent.MoveRejected(Player.PLAYER_1, "invalid shot"),
            GameEvent.Forfeited(Player.PLAYER_2, "a move took 501 ms"),
        )

    @Test
    fun `rejections and forfeits are printed with their reasons`() {
        val out = ByteArrayOutputStream()

        events.forEach(DiagnosticsPrinter(PrintStream(out))::onEvent)

        assertThat(out.toString().lines().filter { it.isNotEmpty() }).containsExactly(
            "Rejected move of PLAYER_1: invalid shot",
            "Forfeit of PLAYER_2: a move took 501 ms",
        )
    }

    @Test
    fun `rejections and forfeits stay out of the game log`() {
        val log = StringBuilder()

        events.forEach(GameLogWriter(log, Clock.systemUTC())::onEvent)

        assertThat(log).isEmpty()
    }
}
