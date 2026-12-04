package io.github.piotrpanawas.battleships.bot

import jd.mg.ships.tournament.api.Bot
import jd.mg.ships.tournament.api.Direction.HORIZONTAL
import jd.mg.ships.tournament.api.Position
import jd.mg.ships.tournament.api.ShipPlacement
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalStateException
import org.junit.jupiter.api.Test
import kotlin.random.Random

class PanawasBotTest {
    private val fleetSizes = listOf(5, 4, 4, 3, 3, 3, 2, 2, 2, 2)
    private val allPositions = (0..9).flatMap { y -> (0..9).map { x -> Position(x, y) } }

    /**
     * The tournament contract requires it: the organisers' engine creates the bot without arguments.
     * All other tests use the seeded constructor, so none of them would notice its removal.
     */
    @Test
    fun `has a public no-argument constructor`() {
        val bot = PanawasBot::class.java.getConstructor().newInstance()

        assertThat(bot.chooseShot(allPositions)).isIn(allPositions)
    }

    @Test
    fun `same seed gives the same fleet and the same shots`() {
        val first = PanawasBot(Random(42))
        val second = PanawasBot(Random(42))

        assertThat(placeFleet(first)).isEqualTo(placeFleet(second))
        assertThat(shoot(first, 100)).isEqualTo(shoot(second, 100))
    }

    @Test
    fun `places a valid fleet when asked for one ship at a time`() {
        val fleet = placeFleet(PanawasBot(Random(1)))

        assertThat(fleet.map { it.size }).containsExactlyInAnyOrderElementsOf(fleetSizes)
        fleet.forEachIndexed { index, ship ->
            assertThat(isValidPlacement(ship, fleet.take(index))).describedAs("%s", ship).isTrue()
        }
    }

    @Test
    fun `shoots only at available positions`() {
        val shots = shoot(PanawasBot(Random(1)), 100)

        assertThat(shots).containsExactlyInAnyOrderElementsOf(allPositions)
    }

    @Test
    fun `re-plans when the own fleet diverges from the plan`() {
        val originalPlan = placeFleet(PanawasBot(Random(7)))
        val bot = PanawasBot(Random(7))
        bot.placeShip(emptyList(), fleetSizes)
        val ownFleet = listOf(shipTakingThePlaceOf(originalPlan[1]))
        val remaining = fleetSizes.drop(1)
        assertThat(isValidPlacement(ownFleet.single(), emptyList()))
            .describedAs("a fleet an engine could accept")
            .isTrue()

        val ship = bot.placeShip(ownFleet, remaining)

        assertThat(ship.size).isIn(remaining)
        assertThat(isValidPlacement(ship, ownFleet)).isTrue()
    }

    @Test
    fun `re-plans when the previous ship was not accepted`() {
        val bot = PanawasBot(Random(7))
        val rejected = bot.placeShip(emptyList(), fleetSizes)

        val retry = bot.placeShip(emptyList(), fleetSizes)

        assertThat(retry.size).describedAs("a new plan starts with the largest ship again").isEqualTo(rejected.size)
        assertThat(isValidPlacement(retry, emptyList())).isTrue()
    }

    @Test
    fun `keeps the plan when the own fleet is only reordered`() {
        val planned = placeFleet(PanawasBot(Random(7)))
        val bot = PanawasBot(Random(7))
        val fleet = mutableListOf<ShipPlacement>()
        val remaining = fleetSizes.toMutableList()

        repeat(fleetSizes.size) {
            val ship = bot.placeShip(fleet.reversed(), remaining.toList())
            fleet += ship
            remaining.remove(ship.size)
        }

        assertThat(fleet).isEqualTo(planned)
    }

    @Test
    fun `restarts the plan after a dead end`() {
        // Only x = 0..6 of the top row is free. Two size 3 ships fit only if the first starts at
        // x = 0 or 4; starting at 1, 2 or 3 is a dead end.
        val ownFleet = rowsFrom(2) + ShipPlacement(2, Position(8, 0), HORIZONTAL)

        repeat(20) { seed ->
            val ship = PanawasBot(Random(seed)).placeShip(ownFleet, listOf(3, 3))

            assertThat(ship).isIn(
                ShipPlacement(3, Position(0, 0), HORIZONTAL),
                ShipPlacement(3, Position(4, 0), HORIZONTAL),
            )
        }
    }

    @Test
    fun `still returns a valid ship when the whole fleet cannot be completed`() {
        // Only x = 0..2 of the top row is free: room for the size 3 ship or the size 2 one, not both.
        val ownFleet = rowsFrom(2) + ShipPlacement(6, Position(4, 0), HORIZONTAL)

        val ship = PanawasBot(Random(1)).placeShip(ownFleet, listOf(2, 3))

        assertThat(ship.size).isIn(2, 3)
        assertThat(isValidPlacement(ship, ownFleet)).isTrue()
    }

    @Test
    fun `fails fast when no remaining ship fits anywhere`() {
        assertThatIllegalStateException().isThrownBy {
            PanawasBot(Random(1)).placeShip(rowsFrom(0), listOf(2))
        }
    }

    /**
     * A size 5 ship reported as accepted instead of the first one, lying where the bot meant to put
     * its [next] ship.
     */
    private fun shipTakingThePlaceOf(next: ShipPlacement) = next.copy(size = 5)

    /** Ships filling every row from [firstRow] down; only their occupied positions matter here. */
    private fun rowsFrom(firstRow: Int) = (firstRow..9).map { y -> ShipPlacement(10, Position(0, y), HORIZONTAL) }

    private fun placeFleet(bot: Bot): List<ShipPlacement> {
        val fleet = mutableListOf<ShipPlacement>()
        val remaining = fleetSizes.toMutableList()
        while (remaining.isNotEmpty()) {
            val ship = bot.placeShip(fleet.toList(), remaining.toList())
            assertThat(remaining.remove(ship.size)).isTrue()
            fleet += ship
        }
        return fleet
    }

    private fun shoot(
        bot: Bot,
        count: Int,
    ): List<Position> {
        val available = allPositions.toMutableList()
        return List(count) { bot.chooseShot(available.toList()).also { assertThat(available.remove(it)).isTrue() } }
    }
}
