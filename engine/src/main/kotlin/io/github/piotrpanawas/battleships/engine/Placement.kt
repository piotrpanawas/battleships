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
): Boolean =
    placement.hasOneOfSizes(remainingShipSizes) &&
        placement.liesOnBoard() &&
        !placement.overlapsOrSharesEdgeWithAny(acceptedShips)

internal fun Position.isOnBoard(): Boolean = x in 0 until BOARD_SIZE && y in 0 until BOARD_SIZE

internal fun ShipPlacement.positions(): List<Position> =
    List(size) { offset ->
        when (direction) {
            Direction.HORIZONTAL -> Position(position.x + offset, position.y)
            Direction.VERTICAL -> Position(position.x, position.y + offset)
        }
    }

private fun ShipPlacement.hasOneOfSizes(sizes: List<Int>): Boolean = size > 0 && size in sizes

/** Checks the first position before computing the last one, so that huge coordinates cannot overflow. */
private fun ShipPlacement.liesOnBoard(): Boolean = position.isOnBoard() && positions().last().isOnBoard()

private fun ShipPlacement.overlapsOrSharesEdgeWithAny(ships: List<ShipPlacement>): Boolean {
    val takenPositions = ships.flatMap { it.positions() }
    return positions().any { own -> takenPositions.any { taken -> own.overlapsOrSharesEdgeWith(taken) } }
}

/** Manhattan distance: 0 is the same position, 1 a shared edge, a corner is already 2. */
private fun Position.overlapsOrSharesEdgeWith(other: Position): Boolean = abs(x - other.x) + abs(y - other.y) <= 1
