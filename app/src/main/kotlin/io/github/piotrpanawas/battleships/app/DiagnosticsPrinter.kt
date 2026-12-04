package io.github.piotrpanawas.battleships.app

import io.github.piotrpanawas.battleships.engine.GameEvent
import io.github.piotrpanawas.battleships.engine.GameListener
import java.io.PrintStream

/** Prints why moves were rejected and why a game was forfeited. */
class DiagnosticsPrinter(
    private val out: PrintStream,
) : GameListener {
    override fun onEvent(event: GameEvent) {
        when (event) {
            is GameEvent.MoveRejected -> out.println("Rejected move of ${event.player}: ${event.reason}")
            is GameEvent.Forfeited -> out.println("Forfeit of ${event.player}: ${event.reason}")
            is GameEvent.ShipPlaced, is GameEvent.ShotFired, is GameEvent.GameOver -> Unit
        }
    }
}
