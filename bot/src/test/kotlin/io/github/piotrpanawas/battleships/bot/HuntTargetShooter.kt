package io.github.piotrpanawas.battleships.bot

import jd.mg.ships.tournament.api.Position
import jd.mg.ships.tournament.api.Shot
import jd.mg.ships.tournament.api.ShotResult
import kotlin.random.Random

/** The shooting half of a bot. */
internal interface Shooter {
    fun chooseShot(availablePositions: List<Position>): Position

    fun onShotResult(shot: Shot)
}

/** Baseline for the benchmark: hunts on one checkerboard colour, then targets the neighbours of hits. */
internal class HuntTargetShooter(
    private val random: Random,
) : Shooter {
    private val targets = mutableListOf<Position>()

    override fun chooseShot(availablePositions: List<Position>): Position {
        while (targets.isNotEmpty()) {
            val target = targets.removeAt(targets.lastIndex)
            if (target in availablePositions) return target
        }
        val hunted = availablePositions.filter { (it.x + it.y) % 2 == 0 }
        return hunted.ifEmpty { availablePositions }.random(random)
    }

    override fun onShotResult(shot: Shot) {
        if (shot.result != ShotResult.MISS) targets += shot.position.withEdgeNeighbours()
    }
}
