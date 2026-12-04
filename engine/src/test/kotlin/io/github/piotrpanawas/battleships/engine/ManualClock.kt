package io.github.piotrpanawas.battleships.engine

import jd.mg.ships.tournament.api.Bot
import jd.mg.ships.tournament.api.Position
import jd.mg.ships.tournament.api.ShipPlacement
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

/** A clock that moves only when [advance] is called. */
class ManualClock : Clock() {
    private var now = Instant.EPOCH

    fun advance(millis: Long) {
        now = now.plusMillis(millis)
    }

    override fun instant(): Instant = now

    override fun getZone(): ZoneId = ZoneOffset.UTC

    override fun withZone(zone: ZoneId): Clock = this
}

/** [bot], taking the given time on [clock] for each move. */
class DelayedBot(
    private val bot: Bot,
    private val clock: ManualClock,
    private val placementMillis: Long = 0,
    private val shotMillis: Long = 0,
) : Bot by bot {
    override fun placeShip(
        ownFleet: List<ShipPlacement>,
        remainingShipSizes: List<Int>,
    ): ShipPlacement {
        clock.advance(placementMillis)
        return bot.placeShip(ownFleet, remainingShipSizes)
    }

    override fun chooseShot(availablePositions: List<Position>): Position {
        clock.advance(shotMillis)
        return bot.chooseShot(availablePositions)
    }
}
