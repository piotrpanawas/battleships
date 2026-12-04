package io.github.piotrpanawas.battleships.bot

import jd.mg.ships.tournament.api.Bot
import jd.mg.ships.tournament.api.Position
import jd.mg.ships.tournament.api.ShipPlacement
import kotlin.random.Random

/**
 * The competition bot: a random valid fleet and random shots.
 *
 * It remembers nothing about its fleet, as the engine passes the accepted ships on every call.
 * All its choices come from [random], so a seeded instance can be replayed.
 */
class PanawasBot(
    private val random: Random,
) : Bot {
    constructor() : this(Random.Default)

    private val planner = FleetPlanner(random)

    override fun placeShip(
        ownFleet: List<ShipPlacement>,
        remainingShipSizes: List<Int>,
    ): ShipPlacement = planner.nextShip(ownFleet, remainingShipSizes)

    override fun chooseShot(availablePositions: List<Position>): Position = availablePositions.random(random)
}
