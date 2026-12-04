package io.github.piotrpanawas.battleships.bot

import jd.mg.ships.tournament.api.Direction
import jd.mg.ships.tournament.api.Position
import jd.mg.ships.tournament.api.ShipPlacement
import kotlin.random.Random

private const val MAX_ATTEMPTS = 100

/**
 * Chooses where to put the next ship of a fleet, by planning all the ships still missing from it.
 *
 * The placement rules are deliberately part of the bot: it is copied into the tournament engine
 * as source code and cannot rely on our engine.
 */
internal class FleetPlanner(
    private val random: Random,
) {
    /**
     * Returns a ship of one of the [sizes] that is valid next to [fleet] and leaves room for the others.
     *
     * All the missing ships are planned, largest first, and only the first one is returned. Each is picked
     * at random among its valid placements; a dead end restarts the plan. The number of restarts is limited,
     * because [fleet] may leave no room for all the sizes. In that case any valid ship is returned, so that
     * the current move is still valid.
     */
    fun nextShip(
        fleet: List<ShipPlacement>,
        sizes: List<Int>,
    ): ShipPlacement {
        val largestFirst = sizes.sortedDescending()
        return planAllShips(fleet, largestFirst)?.first() ?: anyValidShip(fleet, largestFirst)
    }

    private fun planAllShips(
        fleet: List<ShipPlacement>,
        sizes: List<Int>,
    ): List<ShipPlacement>? =
        (1..MAX_ATTEMPTS)
            .asSequence()
            .mapNotNull { tryPlanningAllShips(fleet, sizes) }
            .firstOrNull()

    /** Returns null on a dead end: the earlier picks left no room for a later ship. */
    private fun tryPlanningAllShips(
        fleet: List<ShipPlacement>,
        sizes: List<Int>,
    ): List<ShipPlacement>? {
        val planned = mutableListOf<ShipPlacement>()
        for (size in sizes) {
            planned += randomValidShip(size, fleet + planned) ?: return null
        }
        return planned
    }

    private fun anyValidShip(
        fleet: List<ShipPlacement>,
        sizes: List<Int>,
    ): ShipPlacement {
        val ship = sizes.mapNotNull { randomValidShip(it, fleet) }.firstOrNull()
        return checkNotNull(ship) { "No ship of sizes $sizes fits next to $fleet" }
    }

    private fun randomValidShip(
        size: Int,
        fleet: List<ShipPlacement>,
    ): ShipPlacement? {
        val blocked = positionsBlockedBy(fleet)
        val validShips = allShipsOfSize(size).filter { it.liesOnBoard() && it.avoids(blocked) }
        return validShips.randomOrNull(random)
    }

    /** Every ship of [size] that starts on the board; it may still stick out of it. */
    private fun allShipsOfSize(size: Int): List<ShipPlacement> =
        Direction.values().flatMap { direction ->
            allBoardPositions.map { position -> ShipPlacement(size, position, direction) }
        }

    /** Positions no new ship may occupy: those of [fleet] and those sharing an edge with them. */
    private fun positionsBlockedBy(fleet: List<ShipPlacement>): Set<Position> =
        fleet
            .flatMap { it.positions() }
            .flatMap { it.withEdgeNeighbours() }
            .toSet()

    private fun ShipPlacement.avoids(blocked: Set<Position>): Boolean = positions().none { it in blocked }
}
