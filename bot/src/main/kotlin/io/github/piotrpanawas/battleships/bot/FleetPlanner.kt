package io.github.piotrpanawas.battleships.bot

import jd.mg.ships.tournament.api.Direction
import jd.mg.ships.tournament.api.Position
import jd.mg.ships.tournament.api.ShipPlacement
import kotlin.random.Random

private const val BOARD_SIZE = 10
private const val MAX_ATTEMPTS = 100

/**
 * Plans where to put the ships that are still missing from a fleet.
 *
 * The placement rules are deliberately part of the bot: it is copied into the tournament engine
 * as source code and cannot rely on our engine.
 */
internal class FleetPlanner(
    private val random: Random,
) {
    private val allPlacements =
        listOf(Direction.HORIZONTAL, Direction.VERTICAL).flatMap { direction ->
            (0 until BOARD_SIZE).flatMap { y ->
                (0 until BOARD_SIZE).map { x -> Position(x, y) to direction }
            }
        }

    /**
     * Returns ships of the given [sizes], largest first, that are valid next to [fleet] and each other.
     *
     * Each ship is picked at random among its valid placements; a dead end restarts the plan. The number
     * of restarts is limited, because [fleet] may leave no room for all the sizes. In that case a single
     * valid ship is returned, so that the current move is still valid.
     */
    fun plan(
        fleet: List<ShipPlacement>,
        sizes: List<Int>,
    ): List<ShipPlacement> {
        val largestFirst = sizes.sortedDescending()
        repeat(MAX_ATTEMPTS) {
            val ships = tryPlan(fleet, largestFirst)
            if (ships != null) return ships
        }
        val anyShip = largestFirst.firstNotNullOfOrNull { randomShip(it, fleet) }
        return listOf(checkNotNull(anyShip) { "No ship of sizes $sizes fits next to $fleet" })
    }

    private fun tryPlan(
        fleet: List<ShipPlacement>,
        sizes: List<Int>,
    ): List<ShipPlacement>? {
        val ships = mutableListOf<ShipPlacement>()
        for (size in sizes) {
            ships += randomShip(size, fleet + ships) ?: return null
        }
        return ships
    }

    private fun randomShip(
        size: Int,
        fleet: List<ShipPlacement>,
    ): ShipPlacement? {
        val blocked = fleet.flatMap { it.cells() }.flatMap { it.withNeighbours() }.toSet()
        val candidates =
            allPlacements
                .map { (position, direction) -> ShipPlacement(size, position, direction) }
                .filter { ship -> ship.cells().all { it.isOnBoard() && it !in blocked } }
        return if (candidates.isEmpty()) null else candidates.random(random)
    }

    private fun ShipPlacement.cells(): List<Position> =
        List(size) { offset ->
            if (direction == Direction.HORIZONTAL) {
                Position(position.x + offset, position.y)
            } else {
                Position(position.x, position.y + offset)
            }
        }

    /** The position itself and the four sharing an edge with it; corners are free to touch. */
    private fun Position.withNeighbours(): List<Position> =
        listOf(this, Position(x - 1, y), Position(x + 1, y), Position(x, y - 1), Position(x, y + 1))

    private fun Position.isOnBoard(): Boolean = x in 0 until BOARD_SIZE && y in 0 until BOARD_SIZE
}
