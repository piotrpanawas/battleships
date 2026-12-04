package io.github.piotrpanawas.battleships.bot

import jd.mg.ships.tournament.api.Direction
import jd.mg.ships.tournament.api.Position
import jd.mg.ships.tournament.api.ShipPlacement

/** Test oracle for valid placements, deliberately written independently of the bot. */
internal fun isValidPlacement(
    ship: ShipPlacement,
    fleet: List<ShipPlacement>,
): Boolean {
    val taken = fleet.flatMap { it.positions() }.toSet()
    return ship.positions().all { position ->
        position.x in 0..9 &&
            position.y in 0..9 &&
            (position.neighbours() + position).none { it in taken }
    }
}

private fun ShipPlacement.positions(): List<Position> =
    (0 until size).map { offset ->
        if (direction == Direction.HORIZONTAL) {
            Position(position.x + offset, position.y)
        } else {
            Position(position.x, position.y + offset)
        }
    }

private fun Position.neighbours(): List<Position> =
    listOf(Position(x - 1, y), Position(x + 1, y), Position(x, y - 1), Position(x, y + 1))
