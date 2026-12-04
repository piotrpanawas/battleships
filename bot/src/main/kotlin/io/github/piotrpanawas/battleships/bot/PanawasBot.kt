package io.github.piotrpanawas.battleships.bot

import jd.mg.ships.tournament.api.Bot
import jd.mg.ships.tournament.api.Position
import jd.mg.ships.tournament.api.ShipPlacement
import jd.mg.ships.tournament.api.Shot
import kotlin.random.Random

/**
 * The competition bot: a random valid fleet and shots aimed with a probability density map.
 *
 * It remembers nothing about its fleet, as the engine passes the accepted ships on every call;
 * it does remember the results of its shots. All its choices come from [random], so a seeded
 * instance can be replayed.
 */
class PanawasBot(
    private val random: Random,
) : Bot {
    constructor() : this(Random.Default)

    private val fleetPlanner = FleetPlanner(random)
    private val shotPlanner = ShotPlanner(random)

    override fun placeShip(
        ownFleet: List<ShipPlacement>,
        remainingShipSizes: List<Int>,
    ): ShipPlacement = fleetPlanner.nextShip(ownFleet, remainingShipSizes)

    override fun chooseShot(availablePositions: List<Position>): Position = shotPlanner.nextShot(availablePositions)

    override fun onShotResult(shot: Shot) = shotPlanner.record(shot)
}
