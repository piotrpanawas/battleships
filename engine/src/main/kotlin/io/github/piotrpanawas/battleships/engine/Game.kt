package io.github.piotrpanawas.battleships.engine

import jd.mg.ships.tournament.api.Bot
import java.time.Clock
import kotlin.random.Random

/**
 * A single game between the bots of player 1 and player 2.
 *
 * [random] makes the draw, [clock] times the moves and [listener] receives the game events.
 * An instance plays one game only.
 */
public class Game(
    private val player1: Bot,
    private val player2: Bot,
    private val random: Random,
    private val clock: Clock,
    private val listener: GameListener,
) {
    /** Plays the game to the end and returns its result. */
    public fun play(): GameResult = TODO("game loop, see #9")
}
