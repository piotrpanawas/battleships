package io.github.piotrpanawas.battleships.engine

import jd.mg.ships.tournament.api.Position
import jd.mg.ships.tournament.api.ShipPlacement
import jd.mg.ships.tournament.api.Shot
import jd.mg.ships.tournament.api.ShotResult

private val FLEET_SHIP_SIZES = listOf(5, 4, 4, 3, 3, 3, 2, 2, 2, 2)

/** All 100 positions of the board, row by row: (0,0), (1,0) … (9,0), (0,1) … (9,9). */
private val ALL_POSITIONS = List(BOARD_SIZE * BOARD_SIZE) { Position(it % BOARD_SIZE, it / BOARD_SIZE) }

/**
 * One player's board: its fleet and the shots it has received.
 *
 * Ships are placed first; shots are accepted only once the fleet is valid. The returned lists are
 * snapshots, safe to hand to a bot.
 */
public class Board {
    private val ships = mutableListOf<ShipPlacement>()
    private val unplacedSizes = FLEET_SHIP_SIZES.toMutableList()
    private val shotPositions = mutableSetOf<Position>()

    /** The accepted ships, in the order they were placed. */
    public val fleet: List<ShipPlacement> get() = ships.toList()

    /** Sizes still to be placed, largest first. */
    public val remainingShipSizes: List<Int> get() = unplacedSizes.toList()

    /** Whether every required ship has been placed. */
    public val hasValidFleet: Boolean get() = unplacedSizes.isEmpty()

    /** Positions not shot at yet, row by row from the top-left. */
    public val availablePositions: List<Position> get() = ALL_POSITIONS.filterNot { it in shotPositions }

    /** Whether the fleet is valid and every ship in it is sunk. */
    public val allShipsSunk: Boolean get() = hasValidFleet && ships.all { it.isSunk() }

    /** Accepts [placement] into the fleet. Throws [IllegalArgumentException] if it is not a valid placement. */
    public fun place(placement: ShipPlacement) {
        require(isValidPlacement(placement, ships, unplacedSizes)) { "Invalid placement: $placement" }
        ships.add(placement)
        unplacedSizes.remove(placement.size) // one occurrence only
    }

    /**
     * Resolves a shot at [position]. Throws [IllegalArgumentException] if the position is off the board
     * or was already shot at, and [IllegalStateException] if the fleet is not valid yet.
     */
    public fun shoot(position: Position): Shot {
        check(hasValidFleet) { "Cannot shoot before the fleet is valid" }
        require(position.isOnBoard()) { "Shot off the board: $position" }
        require(shotPositions.add(position)) { "Position already shot at: $position" }
        val ship = ships.find { position in it.positions() }
        return when {
            ship == null -> Shot(position, ShotResult.MISS)
            ship.isSunk() -> Shot(position, ShotResult.SUNK, ship)
            else -> Shot(position, ShotResult.HIT)
        }
    }

    private fun ShipPlacement.isSunk(): Boolean = shotPositions.containsAll(positions())
}
