package io.github.piotrpanawas.battleships.engine

import jd.mg.ships.tournament.api.Bot
import jd.mg.ships.tournament.api.Position
import jd.mg.ships.tournament.api.ShipPlacement
import jd.mg.ships.tournament.api.Shot

/** Places [fleet] in its order and fires [shots] in their order, recording what the engine passes in. */
class ScriptedBot(
    fleet: List<ShipPlacement>,
    shots: List<Position>,
) : Bot {
    private val placements = ArrayDeque(fleet)
    private val targets = ArrayDeque(shots)

    val offeredPositions = mutableListOf<List<Position>>()
    val results = mutableListOf<Shot>()

    /** The `ownFleet` and `remainingShipSizes` of every [placeShip] call. */
    val placementRequests = mutableListOf<Pair<List<ShipPlacement>, List<Int>>>()

    override fun placeShip(
        ownFleet: List<ShipPlacement>,
        remainingShipSizes: List<Int>,
    ): ShipPlacement {
        placementRequests.add(ownFleet to remainingShipSizes)
        return placements.removeFirst()
    }

    override fun chooseShot(availablePositions: List<Position>): Position {
        offeredPositions.add(availablePositions)
        return targets.removeFirst()
    }

    override fun onShotResult(shot: Shot) {
        results.add(shot)
    }
}
