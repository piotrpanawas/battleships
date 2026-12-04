package io.github.piotrpanawas.battleships.bot

import jd.mg.ships.tournament.api.Direction
import jd.mg.ships.tournament.api.Position
import jd.mg.ships.tournament.api.ShipPlacement

/** Test oracle for valid placements, deliberately written independently of the bot. */
internal fun isValidPlacement(
    ship: ShipPlacement,
    fleet: List<ShipPlacement>,
): Boolean = ship.liesOnBoard() && ship.keepsClearOf(fleet)

private fun ShipPlacement.liesOnBoard(): Boolean = positions().all { it.x in 0..9 && it.y in 0..9 }

/** Neither overlaps nor shares an edge with any ship of [fleet]. */
private fun ShipPlacement.keepsClearOf(fleet: List<ShipPlacement>): Boolean {
    val taken = fleet.flatMap { it.positions() }.toSet()
    return positions().none { position -> position in taken || position.neighbours().any { it in taken } }
}

private fun ShipPlacement.positions(): List<Position> =
    (0 until size).map { offset ->
        if (direction == Direction.HORIZONTAL) {
            Position(position.x + offset, position.y)
        } else {
            Position(position.x, position.y + offset)
        }
    }

private fun Position.neighbours(): List<Position> {
    val offsets = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
    return offsets.map { (dx, dy) -> Position(x + dx, y + dy) }
}
