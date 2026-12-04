package io.github.piotrpanawas.battleships.engine

import jd.mg.ships.tournament.api.ShipPlacement

/** The final state of a game: the winner, the number of shots each player made and both fleets. */
public data class GameResult(
    val winner: Player,
    val player1ShotCount: Int,
    val player2ShotCount: Int,
    val player1Fleet: List<ShipPlacement>,
    val player2Fleet: List<ShipPlacement>,
)
