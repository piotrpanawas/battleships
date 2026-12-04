package io.github.piotrpanawas.battleships.bot

import jd.mg.ships.tournament.api.Position
import jd.mg.ships.tournament.api.ShipPlacement
import jd.mg.ships.tournament.api.Shot
import jd.mg.ships.tournament.api.ShotResult
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.lang.System.Logger.Level
import kotlin.random.Random

private const val GAMES = 200
private const val MOVE_BUDGET_NANOS = 100_000_000L
private val FLEET_SIZES = listOf(5, 4, 4, 3, 3, 3, 2, 2, 2, 2)

/** Compares the competition bot with the baseline, shooting at the same fleets. */
class ShotBenchmarkTest {
    private val logger = System.getLogger(ShotBenchmarkTest::class.java.name)
    private var slowestShotNanos = 0L
    private var slowestPlacementNanos = 0L

    @Test
    fun `needs fewer shots than hunt and target and moves quickly`() {
        val density = (0 until GAMES).map { shotsToSink(enemyFleet(it), competitionBot(it)) }
        val baseline = (0 until GAMES).map { shotsToSink(enemyFleet(it), HuntTargetShooter(Random(it))) }

        report("density:     mean=${density.average()} median=${median(density)} max=${density.maxOrNull()}")
        report("hunt/target: mean=${baseline.average()} median=${median(baseline)} max=${baseline.maxOrNull()}")
        report("slowest chooseShot=${slowestShotNanos / 1e6} ms, placeShip=${slowestPlacementNanos / 1e6} ms")
        assertThat(density.average()).isLessThan(baseline.average())
        assertThat(slowestShotNanos).isLessThan(MOVE_BUDGET_NANOS)
        assertThat(slowestPlacementNanos).isLessThan(MOVE_BUDGET_NANOS)
    }

    private fun report(message: String) = logger.log(Level.INFO, message)

    private fun competitionBot(seed: Int): Shooter {
        val bot = PanawasBot(Random(seed))
        return object : Shooter {
            override fun chooseShot(availablePositions: List<Position>): Position {
                val start = System.nanoTime()
                val position = bot.chooseShot(availablePositions)
                slowestShotNanos = maxOf(slowestShotNanos, System.nanoTime() - start)
                return position
            }

            override fun onShotResult(shot: Shot) = bot.onShotResult(shot)
        }
    }

    private fun enemyFleet(seed: Int): List<ShipPlacement> {
        val bot = PanawasBot(Random(seed + GAMES))
        val fleet = mutableListOf<ShipPlacement>()
        val remaining = FLEET_SIZES.toMutableList()
        while (remaining.isNotEmpty()) {
            val start = System.nanoTime()
            val ship = bot.placeShip(fleet.toList(), remaining.toList())
            slowestPlacementNanos = maxOf(slowestPlacementNanos, System.nanoTime() - start)
            remaining.remove(ship.size)
            fleet += ship
        }
        return fleet
    }

    private fun shotsToSink(
        fleet: List<ShipPlacement>,
        shooter: Shooter,
    ): Int {
        val available = allBoardPositions.toMutableList()
        val hits = mutableSetOf<Position>()
        val shipPositions = fleet.sumOf { it.size }
        while (hits.size < shipPositions) {
            val position = shooter.chooseShot(available.toList())
            check(available.remove(position)) { "Shot at unavailable $position" }
            shooter.onShotResult(answer(position, fleet, hits))
        }
        return allBoardPositions.size - available.size
    }

    private fun answer(
        position: Position,
        fleet: List<ShipPlacement>,
        hits: MutableSet<Position>,
    ): Shot {
        val ship = fleet.firstOrNull { position in it.positions() } ?: return Shot(position, ShotResult.MISS)
        hits += position
        val sunk = hits.containsAll(ship.positions())
        return if (sunk) Shot(position, ShotResult.SUNK, ship) else Shot(position, ShotResult.HIT)
    }

    private fun median(values: List<Int>): Double {
        val sorted = values.sorted()
        return (sorted[(sorted.size - 1) / 2] + sorted[sorted.size / 2]) / 2.0
    }
}
