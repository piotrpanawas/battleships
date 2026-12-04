package io.github.piotrpanawas.battleships.bot

import jd.mg.ships.tournament.api.Direction.HORIZONTAL
import jd.mg.ships.tournament.api.Direction.VERTICAL
import jd.mg.ships.tournament.api.Position
import jd.mg.ships.tournament.api.ShipPlacement
import jd.mg.ships.tournament.api.Shot
import jd.mg.ships.tournament.api.ShotResult.HIT
import jd.mg.ships.tournament.api.ShotResult.MISS
import jd.mg.ships.tournament.api.ShotResult.SUNK
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import kotlin.random.Random

class ShotStrategyTest {
    private val everyPosition = (0..9).flatMap { y -> (0..9).map { x -> Position(x, y) } }
    private val available = everyPosition.toMutableList()

    @Test
    fun `shoots next to a hit`() =
        forManySeeds { bot ->
            val hit = bot.shootAndReceive { Shot(it, HIT) }

            assertThat(bot.chooseShot(available.toList())).isIn(edgeNeighbours(hit))
        }

    @Test
    fun `follows the line of two hits`() =
        forManySeeds { bot ->
            val first = bot.shootAndReceive { Shot(it, HIT) }
            val second = bot.shootAndReceive { Shot(it, HIT) }

            val next = bot.chooseShot(available.toList())

            if (first.y == second.y) {
                assertThat(next.y).isEqualTo(first.y)
            } else {
                assertThat(next.x).isEqualTo(first.x)
            }
        }

    @Test
    fun `never shoots next to the side of a sunk ship`() =
        forManySeeds { bot ->
            val first = bot.shootAndReceive { Shot(it, HIT) }
            val second = bot.shootAndReceive { Shot(it, SUNK, shipOver(first, it)) }
            val forbidden = edgeNeighbours(first) + edgeNeighbours(second)

            repeat(40) {
                assertThat(bot.shootAndReceive { Shot(it, MISS) }).isNotIn(forbidden)
            }
        }

    @Test
    fun `ignores a result for a position it did not just shoot`() =
        forManySeeds { bot ->
            val shot = bot.chooseShot(available.toList())
            bot.onShotResult(Shot(Position((shot.x + 5) % 10, (shot.y + 5) % 10), HIT))
            available.remove(shot)
            bot.onShotResult(Shot(shot, HIT))

            assertThat(bot.chooseShot(available.toList())).isIn(edgeNeighbours(shot))
        }

    @Test
    fun `returns the only available position even if no ship fits there`() {
        val last = Position(3, 3)

        assertThat(PanawasBot(Random(1)).chooseShot(listOf(last))).isEqualTo(last)
    }

    private fun forManySeeds(scenario: (PanawasBot) -> Unit) =
        repeat(30) { seed ->
            available.clear()
            available += everyPosition
            scenario(PanawasBot(Random(seed)))
        }

    private fun PanawasBot.shootAndReceive(result: (Position) -> Shot): Position {
        val position = chooseShot(available.toList())
        assertThat(available.remove(position)).isTrue()
        onShotResult(result(position))
        return position
    }

    /** The size 2 ship made of two neighbouring positions. */
    private fun shipOver(
        first: Position,
        second: Position,
    ): ShipPlacement {
        val start = Position(minOf(first.x, second.x), minOf(first.y, second.y))
        return ShipPlacement(2, start, if (first.y == second.y) HORIZONTAL else VERTICAL)
    }

    private fun edgeNeighbours(position: Position): List<Position> =
        listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1).map { (dx, dy) -> Position(position.x + dx, position.y + dy) }
}
