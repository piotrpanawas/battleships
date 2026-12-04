package io.github.piotrpanawas.battleships.engine

import jd.mg.ships.tournament.api.Direction
import jd.mg.ships.tournament.api.Position
import jd.mg.ships.tournament.api.ShipPlacement

fun horizontal(
    size: Int,
    x: Int,
    y: Int,
) = ShipPlacement(size, Position(x, y), Direction.HORIZONTAL)

fun vertical(
    size: Int,
    x: Int,
    y: Int,
) = ShipPlacement(size, Position(x, y), Direction.VERTICAL)

/** A valid fleet. The first ship is horizontal, the last one vertical. */
val validFleet =
    listOf(
        horizontal(5, 0, 0),
        horizontal(4, 0, 2),
        horizontal(4, 5, 2),
        horizontal(3, 0, 4),
        horizontal(3, 4, 4),
        horizontal(3, 0, 6),
        horizontal(2, 4, 6),
        horizontal(2, 7, 6),
        horizontal(2, 0, 8),
        vertical(2, 9, 8),
    )
