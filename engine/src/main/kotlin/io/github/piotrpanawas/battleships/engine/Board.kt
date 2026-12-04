package io.github.piotrpanawas.battleships.engine

import jd.mg.ships.tournament.api.Position
import jd.mg.ships.tournament.api.ShipPlacement
import jd.mg.ships.tournament.api.Shot

/** One player's board: its fleet and the shots it has received. */
public class Board {
    public val fleet: List<ShipPlacement> get() = TODO()
    public val remainingShipSizes: List<Int> get() = TODO()
    public val hasValidFleet: Boolean get() = TODO()
    public val availablePositions: List<Position> get() = TODO()
    public val allShipsSunk: Boolean get() = TODO()

    public fun place(placement: ShipPlacement): Unit = TODO()

    public fun shoot(position: Position): Shot = TODO()
}
