package io.github.piotrpanawas.battleships.bot

import jd.mg.ships.tournament.api.Bot
import jd.mg.ships.tournament.api.Position
import jd.mg.ships.tournament.api.ShipPlacement
import kotlin.random.Random

/**
 * The competition bot: a random valid fleet and random shots.
 *
 * All its choices come from [random], so a seeded instance can be replayed.
 */
class PanawasBot(
    private val random: Random,
) : Bot {
    constructor() : this(Random.Default)

    private val planner = FleetPlanner(random)

    /** Ships still to be returned. */
    private var plan = emptyList<ShipPlacement>()

    /** What `ownFleet` should be on the next call, if the last ship was accepted. */
    private var expectedFleet = emptyList<ShipPlacement>()

    override fun placeShip(
        ownFleet: List<ShipPlacement>,
        remainingShipSizes: List<Int>,
    ): ShipPlacement {
        if (!planStillHolds(ownFleet, remainingShipSizes)) {
            plan = planner.plan(ownFleet, remainingShipSizes)
        }
        return takeNextPlannedShip(ownFleet)
    }

    override fun chooseShot(availablePositions: List<Position>): Position = availablePositions.random(random)

    private fun planStillHolds(
        ownFleet: List<ShipPlacement>,
        remainingShipSizes: List<Int>,
    ): Boolean = isExpectedFleet(ownFleet) && isPlanFor(remainingShipSizes)

    /** The order of the ships does not matter, as the contract does not promise any. */
    private fun isExpectedFleet(ownFleet: List<ShipPlacement>): Boolean = ownFleet.toSet() == expectedFleet.toSet()

    private fun isPlanFor(shipSizes: List<Int>): Boolean = plan.map { it.size }.sorted() == shipSizes.sorted()

    private fun takeNextPlannedShip(ownFleet: List<ShipPlacement>): ShipPlacement {
        val ship = plan.first()
        plan = plan.drop(1)
        expectedFleet = ownFleet + ship
        return ship
    }
}
