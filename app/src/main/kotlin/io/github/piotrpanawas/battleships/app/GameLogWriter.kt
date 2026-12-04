package io.github.piotrpanawas.battleships.app

import io.github.piotrpanawas.battleships.engine.GameEvent
import io.github.piotrpanawas.battleships.engine.GameListener
import io.github.piotrpanawas.battleships.engine.GameResult
import io.github.piotrpanawas.battleships.engine.Player
import jd.mg.ships.tournament.api.ShipPlacement
import jd.mg.ships.tournament.api.Shot
import jd.mg.ships.tournament.api.ShotResult
import java.time.Clock
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS")

/**
 * Writes the game log to [out] from player 1's perspective, one line per entry, each starting with the
 * time [clock] shows when the event arrives.
 */
class GameLogWriter(
    private val out: Appendable,
    private val clock: Clock,
) : GameListener {
    override fun onEvent(event: GameEvent) {
        when (event) {
            is GameEvent.ShipPlaced -> logPlacement(event)

            is GameEvent.ShotFired -> logShot(event)

            is GameEvent.GameOver -> logGameOver(event.result)

            // Diagnostics, never part of the game log.
            is GameEvent.MoveRejected, is GameEvent.Forfeited -> Unit
        }
    }

    /** Player 2's placements stay hidden until the game is over. */
    private fun logPlacement(event: GameEvent.ShipPlaced) {
        if (event.player == Player.PLAYER_1) writeLine("place-ship: ${describe(event.placement)}")
    }

    private fun logShot(event: GameEvent.ShotFired) {
        val entry =
            when (event.player) {
                Player.PLAYER_1 -> "shot"
                Player.PLAYER_2 -> "enemy-shot"
            }
        val position = event.shot.position
        writeLine("$entry: pos=(${position.x},${position.y}) result=${describeResult(event.shot)}")
    }

    private fun logGameOver(result: GameResult) {
        writeLine(
            "game-over: result=${describeForPlayer1(result)} total-shots=${result.player1ShotCount} " +
                "enemy-total-shots=${result.player2ShotCount}",
        )
        result.player2Fleet.forEach { writeLine("enemy-ship: ${describe(it)}") }
    }

    private fun describe(ship: ShipPlacement): String =
        "size=${ship.size} pos=(${ship.position.x},${ship.position.y}) dir=${ship.direction.name.lowercase()}"

    private fun describeResult(shot: Shot): String {
        val result = shot.result.name.lowercase()
        if (shot.result != ShotResult.SUNK) return result
        val sunkShip = checkNotNull(shot.sunkShip) { "A sunk shot without the sunk ship: $shot" }
        return "$result ship-size=${sunkShip.size}"
    }

    /** Ends lines with `\n` on every platform, as the sample log does. */
    private fun writeLine(entry: String) {
        out
            .append(LocalTime.now(clock).format(TIMESTAMP_FORMAT))
            .append(' ')
            .append(entry)
            .append('\n')
    }
}

/** `win` or `loss`, as seen by player 1. */
internal fun describeForPlayer1(result: GameResult): String = if (result.winner == Player.PLAYER_1) "win" else "loss"
