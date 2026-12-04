package io.github.piotrpanawas.battleships.bot

import jd.mg.ships.tournament.api.Direction
import jd.mg.ships.tournament.api.Position
import jd.mg.ships.tournament.api.ShipPlacement

private const val BOARD_SIZE = 10

/** All positions of the board, row by row. */
internal val allBoardPositions: List<Position> =
    (0 until BOARD_SIZE).flatMap { y -> (0 until BOARD_SIZE).map { x -> Position(x, y) } }

internal fun ShipPlacement.positions(): List<Position> =
    List(size) { offset ->
        if (direction == Direction.HORIZONTAL) {
            Position(position.x + offset, position.y)
        } else {
            Position(position.x, position.y + offset)
        }
    }

internal fun ShipPlacement.liesOnBoard(): Boolean = positions().all { it.isOnBoard() }

/** The position itself and those sharing an edge with it; corners are left out, as ships may touch there. */
internal fun Position.withEdgeNeighbours(): List<Position> =
    listOf(this, Position(x - 1, y), Position(x + 1, y), Position(x, y - 1), Position(x, y + 1))

private fun Position.isOnBoard(): Boolean = x in 0 until BOARD_SIZE && y in 0 until BOARD_SIZE
