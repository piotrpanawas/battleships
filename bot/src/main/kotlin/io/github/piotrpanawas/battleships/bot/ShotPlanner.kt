package io.github.piotrpanawas.battleships.bot

import jd.mg.ships.tournament.api.Direction
import jd.mg.ships.tournament.api.Position
import jd.mg.ships.tournament.api.ShipPlacement
import jd.mg.ships.tournament.api.Shot
import jd.mg.ships.tournament.api.ShotResult
import kotlin.random.Random

/** How many times more a placement counts for every hit it explains. */
private const val HIT_WEIGHT = 100L

/**
 * Chooses shots with a probability density map.
 *
 * Every way each ship still afloat could lie, given what is known, adds to the score of the positions
 * it covers, and the highest scoring available position is shot. Placements covering hits weigh much
 * more, so a damaged ship is finished first.
 */
internal class ShotPlanner(
    private val random: Random,
) {
    private val shipsAfloat = mutableListOf(5, 4, 4, 3, 3, 3, 2, 2, 2, 2)

    /** Hits on ships that are still afloat. */
    private val openHits = mutableSetOf<Position>()

    /** Positions that cannot hold a ship still afloat: those of sunk ships and sharing an edge with them. */
    private val ruledOut = mutableSetOf<Position>()

    /** The shot still awaiting its result. */
    private var lastShot: Position? = null

    /** Chooses the next shot and remembers it, to match its result later. */
    fun nextShot(availablePositions: List<Position>): Position {
        val shot = mostLikelyShot(availablePositions)
        lastShot = shot
        return shot
    }

    /** Results for anything but the shot just chosen are ignored, as they would corrupt what is known. */
    fun record(shot: Shot) {
        if (shot.position != lastShot) return
        lastShot = null
        if (shot.result != ShotResult.MISS) openHits += shot.position
        val sunkShip = shot.sunkShip
        if (shot.result == ShotResult.SUNK && sunkShip != null) forget(sunkShip)
    }

    /** Removes a sunk ship from what is still searched for. */
    private fun forget(sunkShip: ShipPlacement) {
        shipsAfloat.remove(sunkShip.size)
        openHits.removeAll(sunkShip.positions().toSet())
        ruledOut += sunkShip.positions().flatMap { it.withEdgeNeighbours() }
    }

    /** Picks at random among the best positions, or among all of them if no ship fits anywhere. */
    private fun mostLikelyShot(availablePositions: List<Position>): Position {
        val candidates = availablePositions.filterNot { it in ruledOut }.toSet()
        val scores = scoresOf(candidates)
        val best = scores.values.maxOrNull() ?: return availablePositions.random(random)
        return scores.filterValues { it == best }.keys.random(random)
    }

    /** Sums, for each candidate, the weights of the possible placements covering it. */
    private fun scoresOf(candidates: Set<Position>): Map<Position, Long> {
        val scores = mutableMapOf<Position, Long>()
        for (size in shipsAfloat) {
            for (positions in placementsBySize.getValue(size)) {
                if (couldBeAfloatAt(positions, candidates)) addScore(scores, positions, candidates)
            }
        }
        return scores
    }

    /** Adds the weight of one placement to the candidates it covers. */
    private fun addScore(
        scores: MutableMap<Position, Long>,
        positions: List<Position>,
        candidates: Set<Position>,
    ) {
        val weight = weightOf(positions)
        for (position in positions) {
            if (position in candidates) scores[position] = (scores[position] ?: 0L) + weight
        }
    }

    /** A ship afloat lies on candidates and hits, but not on hits alone, as it would have been sunk. */
    private fun couldBeAfloatAt(
        positions: List<Position>,
        candidates: Set<Position>,
    ): Boolean =
        liesOnCandidatesOrHits(positions, candidates) &&
            !isHitEverywhere(positions) &&
            !touchesAnotherShipsHit(positions)

    /** Whether no position of the placement is already known to be free of ships afloat. */
    private fun liesOnCandidatesOrHits(
        positions: List<Position>,
        candidates: Set<Position>,
    ): Boolean = positions.all { it in candidates || it in openHits }

    /** Such a ship would have been reported sunk. */
    private fun isHitEverywhere(positions: List<Position>): Boolean = positions.all { it in openHits }

    /** Ships never share an edge, so a hit next to a placement but outside it rules the placement out. */
    private fun touchesAnotherShipsHit(positions: List<Position>): Boolean =
        openHits.any { hit -> hit !in positions && hit.withEdgeNeighbours().any { it in positions } }

    /** [HIT_WEIGHT] to the power of the number of hits the placement covers. */
    private fun weightOf(positions: List<Position>): Long =
        positions.fold(1L) { weight, position -> if (position in openHits) weight * HIT_WEIGHT else weight }

    private companion object {
        /** The positions of every placement lying on the board, computed once. */
        val placementsBySize: Map<Int, List<List<Position>>> = (2..5).associateWith { placementsOfSize(it) }

        fun placementsOfSize(size: Int): List<List<Position>> =
            Direction.values().flatMap { direction ->
                allBoardPositions
                    .map { ShipPlacement(size, it, direction) }
                    .filter { it.liesOnBoard() }
                    .map { it.positions() }
            }
    }
}
