package io.github.piotrpanawas.battleships.bot

import jd.mg.ships.tournament.api.Bot
import jd.mg.ships.tournament.api.Position
import jd.mg.ships.tournament.api.ShipPlacement
import kotlin.random.Random

class PanawasBot(
    private val random: Random,
) : Bot {
    constructor() : this(Random.Default)

    override fun placeShip(
        ownFleet: List<ShipPlacement>,
        remainingShipSizes: List<Int>,
    ): ShipPlacement = TODO()

    override fun chooseShot(availablePositions: List<Position>): Position = TODO()
}
