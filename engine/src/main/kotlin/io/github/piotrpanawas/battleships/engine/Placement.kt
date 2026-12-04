package io.github.piotrpanawas.battleships.engine

import jd.mg.ships.tournament.api.ShipPlacement

/**
 * Whether [placement] is a valid placement next to [acceptedShips]: its size is one of [remainingShipSizes],
 * it lies fully on the board and it neither overlaps nor shares an edge with an accepted ship.
 * Touching at corners is allowed.
 */
public fun isValidPlacement(
    placement: ShipPlacement,
    acceptedShips: List<ShipPlacement>,
    remainingShipSizes: List<Int>,
): Boolean = TODO()
