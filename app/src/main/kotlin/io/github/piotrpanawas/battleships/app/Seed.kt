package io.github.piotrpanawas.battleships.app

import kotlin.random.Random

/**
 * The seed given as `--seed N` in [args], or [randomSeed] when there are no arguments.
 *
 * Throws [IllegalArgumentException] on any other arguments.
 */
fun parseSeed(
    args: List<String>,
    randomSeed: () -> Long,
): Long {
    if (args.isEmpty()) return randomSeed()
    require(isSeedOption(args)) { "Unexpected arguments: ${args.joinToString(" ")}" }
    val value = args.last()
    return requireNotNull(value.toLongOrNull()) { "The seed is not a whole number: $value" }
}

private fun isSeedOption(args: List<String>): Boolean = args.size == 2 && args.first() == "--seed"

/** The separate sources of randomness of one game. */
class GameRandoms(
    val engine: Random,
    val player1: Random,
    val player2: Random,
) {
    companion object {
        /** Derives all of them from [seed], so that the game can be replayed. */
        fun from(seed: Long): GameRandoms {
            val seeds = Random(seed)
            return GameRandoms(
                engine = Random(seeds.nextLong()),
                player1 = Random(seeds.nextLong()),
                player2 = Random(seeds.nextLong()),
            )
        }
    }
}
