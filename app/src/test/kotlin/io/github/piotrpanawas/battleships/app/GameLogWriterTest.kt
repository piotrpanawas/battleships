package io.github.piotrpanawas.battleships.app

import io.github.piotrpanawas.battleships.engine.GameEvent
import io.github.piotrpanawas.battleships.engine.GameResult
import io.github.piotrpanawas.battleships.engine.Player
import jd.mg.ships.tournament.api.Direction
import jd.mg.ships.tournament.api.Position
import jd.mg.ships.tournament.api.ShipPlacement
import jd.mg.ships.tournament.api.Shot
import jd.mg.ships.tournament.api.ShotResult
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

private const val TIME = "19:59:48.680"

class GameLogWriterTest {
    private val log = StringBuilder()
    private val clock = Clock.fixed(Instant.parse("2026-11-19T19:59:48.680Z"), ZoneOffset.UTC)
    private val writer = GameLogWriter(log, clock)

    private val horizontal = ShipPlacement(5, Position(9, 3), Direction.HORIZONTAL)
    private val vertical = ShipPlacement(4, Position(0, 6), Direction.VERTICAL)

    private fun write(vararg events: GameEvent): String {
        events.forEach(writer::onEvent)
        return log.toString()
    }

    /** The game log made of [entries], all written at the fixed time. */
    private fun logLines(vararg entries: String) = entries.joinToString("") { "$TIME $it\n" }

    private fun gameOver(
        winner: Player,
        enemyFleet: List<ShipPlacement> = emptyList(),
    ) = GameEvent.GameOver(GameResult(winner, 48, 47, listOf(horizontal), enemyFleet))

    @Test
    fun `player 1's placements are logged with their direction`() {
        val written =
            write(
                GameEvent.ShipPlaced(Player.PLAYER_1, horizontal),
                GameEvent.ShipPlaced(Player.PLAYER_1, vertical),
            )

        assertThat(written).isEqualTo(
            logLines(
                "place-ship: size=5 pos=(9,3) dir=horizontal",
                "place-ship: size=4 pos=(0,6) dir=vertical",
            ),
        )
    }

    @Test
    fun `player 2's placements are not logged`() {
        assertThat(write(GameEvent.ShipPlaced(Player.PLAYER_2, horizontal))).isEmpty()
    }

    @Test
    fun `shots of both players are logged in order, with all three results`() {
        val written =
            write(
                GameEvent.ShotFired(Player.PLAYER_1, Shot(Position(0, 2), ShotResult.MISS)),
                GameEvent.ShotFired(Player.PLAYER_2, Shot(Position(5, 5), ShotResult.HIT)),
                GameEvent.ShotFired(Player.PLAYER_1, Shot(Position(3, 5), ShotResult.SUNK, vertical)),
                GameEvent.ShotFired(Player.PLAYER_2, Shot(Position(7, 9), ShotResult.SUNK, horizontal)),
            )

        assertThat(
            written,
        ).isEqualTo(
            logLines(
                "shot: pos=(0,2) result=miss",
                "enemy-shot: pos=(5,5) result=hit",
                "shot: pos=(3,5) result=sunk ship-size=4",
                "enemy-shot: pos=(7,9) result=sunk ship-size=5",
            ),
        )
    }

    @Test
    fun `a win is followed by player 2's fleet in placement order`() {
        val written = write(gameOver(Player.PLAYER_1, enemyFleet = listOf(vertical, horizontal)))

        assertThat(
            written,
        ).isEqualTo(
            logLines(
                "game-over: result=win total-shots=48 enemy-total-shots=47",
                "enemy-ship: size=4 pos=(0,6) dir=vertical",
                "enemy-ship: size=5 pos=(9,3) dir=horizontal",
            ),
        )
    }

    @Test
    fun `a game won by player 2 is a loss`() {
        assertThat(write(gameOver(Player.PLAYER_2)))
            .isEqualTo(logLines("game-over: result=loss total-shots=48 enemy-total-shots=47"))
    }

    @Test
    fun `the timestamp is read when the event arrives`() {
        val times = listOf("2026-11-19T08:05:09.007Z", "2026-11-19T08:05:10Z").map(Instant::parse).iterator()
        val ticking =
            object : Clock() {
                override fun getZone(): ZoneId = ZoneOffset.UTC

                override fun withZone(zone: ZoneId): Clock = this

                override fun instant(): Instant = times.next()
            }
        val tickingWriter = GameLogWriter(log, ticking)

        repeat(2) { tickingWriter.onEvent(GameEvent.ShipPlaced(Player.PLAYER_1, horizontal)) }

        assertThat(log.lines().filter { it.isNotEmpty() }.map { it.substringBefore(' ') })
            .containsExactly("08:05:09.007", "08:05:10.000")
    }
}
