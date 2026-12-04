package io.github.piotrpanawas.battleships.engine

import jd.mg.ships.tournament.api.Direction
import jd.mg.ships.tournament.api.Position
import jd.mg.ships.tournament.api.ShipPlacement
import kotlin.math.abs

internal const val BOARD_SIZE = 10

/**
 * Whether [placement] is a valid placement next to [acceptedShips]: its size is one of [remainingShipSizes],
 * it lies fully on the board and it neither overlaps nor shares an edge with an accepted ship.
 * Touching at corners is allowed.
 */
public fun isValidPlacement(
    placement: ShipPlacement,
    acceptedShips: List<ShipPlacement>,
    remainingShipSizes: List<Int>,
): Boolean {
    // The start is checked first, so that computing the other positions cannot overflow.
    if (placement.size <= 0 || placement.size !in remainingShipSizes || !placement.position.isOnBoard()) return false
    val positions = placement.positions()
    val acceptedPositions = acceptedShips.flatMap { it.positions() }
    return positions.last().isOnBoard() &&
        positions.none { position -> acceptedPositions.any { position.overlapsOrSharesEdgeWith(it) } }
}

internal fun Position.isOnBoard(): Boolean = x in 0 until BOARD_SIZE && y in 0 until BOARD_SIZE

internal fun ShipPlacement.positions(): List<Position> =
    List(size) { offset ->
        when (direction) {
            Direction.HORIZONTAL -> Position(position.x + offset, position.y)
            Direction.VERTICAL -> Position(position.x, position.y + offset)
        }
    }

// Manhattan distance: 0 is the same position, 1 a shared edge, a corner is already 2.
private fun Position.overlapsOrSharesEdgeWith(other: Position): Boolean = abs(x - other.x) + abs(y - other.y) <= 1
