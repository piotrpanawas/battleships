package io.github.piotrpanawas.battleships.engine

import jd.mg.ships.tournament.api.ShipPlacement
import jd.mg.ships.tournament.api.Shot

/** Something that happened in a game. Events are reported for both players, in the order they happen. */
public sealed interface GameEvent {
    /** [player] had [placement] accepted into its fleet. */
    public data class ShipPlaced(
        val player: Player,
        val placement: ShipPlacement,
    ) : GameEvent

    /** [player], the shooter, fired [shot] at the other player's board. */
    public data class ShotFired(
        val player: Player,
        val shot: Shot,
    ) : GameEvent

    /** A move of [player] was not accepted, because of [reason]. */
    public data class MoveRejected(
        val player: Player,
        val reason: String,
    ) : GameEvent

    /** [player] lost by breaking a limit, described by [reason]. [GameOver] follows. */
    public data class Forfeited(
        val player: Player,
        val reason: String,
    ) : GameEvent

    /** The game ended with [result]. This is the last event of a game. */
    public data class GameOver(
        val result: GameResult,
    ) : GameEvent
}

/** Receives the events of a game as they happen. */
public fun interface GameListener {
    /** Called once for every [event]. */
    public fun onEvent(event: GameEvent)
}
