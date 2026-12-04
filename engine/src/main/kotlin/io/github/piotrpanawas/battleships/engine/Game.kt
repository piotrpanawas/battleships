package io.github.piotrpanawas.battleships.engine

import jd.mg.ships.tournament.api.Bot
import jd.mg.ships.tournament.api.Position
import jd.mg.ships.tournament.api.ShipPlacement
import java.time.Clock
import kotlin.random.Random

/**
 * A single game between the bots of player 1 and player 2.
 *
 * [random] makes the draw and [listener] receives the game events. [clock] is reserved for the move
 * time limit, which is not enforced yet.
 * An instance plays one game only.
 */
public class Game(
    private val player1: Bot,
    private val player2: Bot,
    private val random: Random,
    private val clock: Clock,
    private val listener: GameListener,
) {
    private var played = false
    private val boards = Player.entries.associateWith { Board() }
    private val shotCounts = Player.entries.associateWith { 0 }.toMutableMap()

    /**
     * Plays the game to the end and returns its result.
     *
     * Throws [IllegalArgumentException] on the first invalid move and [IllegalStateException] if the
     * game was already played. Exceptions thrown by a bot propagate unchanged.
     */
    public fun play(): GameResult {
        check(!played) { "A game can be played only once" }
        played = true

        Player.entries.forEach(::placeFleet)
        val winner = takeTurnsStartingWith(drawFirstShooter())
        return finish(winner)
    }

    private fun placeFleet(player: Player) {
        val board = boardOf(player)
        while (!board.hasValidFleet) {
            val placement = botOf(player).placeShip(board.fleet, board.remainingShipSizes)
            require(isValidPlacement(placement, board.fleet, board.remainingShipSizes)) {
                "$player made an invalid placement: $placement"
            }
            board.place(placement)
            listener.onEvent(GameEvent.ShipPlaced(player, placement))
        }
    }

    private fun drawFirstShooter(): Player = if (random.nextBoolean()) Player.PLAYER_1 else Player.PLAYER_2

    /** Alternates turns until one fleet is sunk and returns the player who sank it. */
    private fun takeTurnsStartingWith(firstShooter: Player): Player {
        var shooter = firstShooter
        while (true) {
            takeTurn(shooter)
            if (hasSunkTheOpposingFleet(shooter)) return shooter
            shooter = shooter.opponent()
        }
    }

    private fun takeTurn(shooter: Player) {
        val bot = botOf(shooter)
        val target = boardOf(shooter.opponent())
        // The bot may mutate the list it gets, so the shot is validated against a fresh one.
        val position: Position = bot.chooseShot(target.availablePositions)
        require(position in target.availablePositions) { "$shooter made an invalid shot: $position" }

        val shot = target.shoot(position)
        shotCounts[shooter] = shotCountOf(shooter) + 1
        listener.onEvent(GameEvent.ShotFired(shooter, shot))
        bot.onShotResult(shot)
    }

    private fun finish(winner: Player): GameResult {
        val result =
            GameResult(
                winner = winner,
                player1ShotCount = shotCountOf(Player.PLAYER_1),
                player2ShotCount = shotCountOf(Player.PLAYER_2),
                player1Fleet = fleetOf(Player.PLAYER_1),
                player2Fleet = fleetOf(Player.PLAYER_2),
            )
        listener.onEvent(GameEvent.GameOver(result))
        return result
    }

    private fun hasSunkTheOpposingFleet(shooter: Player): Boolean = boardOf(shooter.opponent()).allShipsSunk

    private fun botOf(player: Player): Bot =
        when (player) {
            Player.PLAYER_1 -> player1
            Player.PLAYER_2 -> player2
        }

    private fun boardOf(player: Player): Board = boards.getValue(player)

    private fun fleetOf(player: Player): List<ShipPlacement> = boardOf(player).fleet

    private fun shotCountOf(player: Player): Int = shotCounts.getValue(player)
}
