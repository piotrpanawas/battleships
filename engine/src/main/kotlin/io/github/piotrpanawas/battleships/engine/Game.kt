package io.github.piotrpanawas.battleships.engine

import jd.mg.ships.tournament.api.Bot
import jd.mg.ships.tournament.api.Position
import jd.mg.ships.tournament.api.ShipPlacement
import java.time.Clock
import kotlin.random.Random

/**
 * A single game between the bots of player 1 and player 2.
 *
 * [random] makes the draw and [listener] receives the game events.
 *
 * An invalid move (a placement that breaks the rules, a shot at a position that is not available, or an
 * exception or error from `placeShip` or `chooseShot`) is retried by the same player; the third in a row
 * forfeits the game. A move taking more than 500 ms on [clock] forfeits it at once. It is measured after
 * the bot returns (ADR `20261204_120100_move-time-limit-measured-after-return`), so a bot that never
 * returns hangs the game. `onShotResult` is not a move: it is not timed and its exceptions propagate.
 *
 * An instance plays one game only.
 */
public class Game(
    private val player1: Bot,
    private val player2: Bot,
    private val random: Random,
    clock: Clock,
    private val listener: GameListener,
) {
    private var played = false
    private val referee = MoveReferee(clock, listener)
    private val boards = Player.entries.associateWith { Board() }
    private val shotCounts = Player.entries.associateWith { 0 }.toMutableMap()

    /**
     * Plays the game to the end and returns its result.
     *
     * A forfeit is a normal result: the shot counts cover valid shots only and the fleets only the
     * accepted ships, so they can be incomplete or empty.
     *
     * Throws [IllegalStateException] if the game was already played.
     */
    public fun play(): GameResult {
        check(!played) { "A game can be played only once" }
        played = true

        return finish(playForWinner())
    }

    private fun playForWinner(): Player =
        try {
            Player.entries.forEach(::placeFleet)
            takeTurnsStartingWith(drawFirstShooter())
        } catch (forfeit: Forfeit) {
            listener.onEvent(GameEvent.Forfeited(forfeit.loser, forfeit.reason))
            forfeit.loser.opponent()
        }

    private fun placeFleet(player: Player) {
        val board = boardOf(player)
        while (!board.hasValidFleet) {
            val placement =
                referee.requestMove(
                    player,
                    ask = {
                        botOf(player).placeShip(board.fleet.toMutableList(), board.remainingShipSizes.toMutableList())
                    },
                    rejectionOf = { rejectionOfPlacement(it, board) },
                )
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
        val position =
            referee.requestMove(
                shooter,
                // The bot may mutate the list it gets, so the shot is validated against a fresh one.
                ask = { bot.chooseShot(target.availablePositions.toMutableList()) },
                rejectionOf = { chosen -> "invalid shot: $chosen".takeUnless { chosen in target.availablePositions } },
            )

        val shot = target.shoot(position)
        shotCounts[shooter] = shotCounts.getValue(shooter) + 1
        listener.onEvent(GameEvent.ShotFired(shooter, shot))
        bot.onShotResult(shot)
    }

    private fun finish(winner: Player): GameResult {
        val result =
            GameResult(
                winner = winner,
                player1ShotCount = shotCounts.getValue(Player.PLAYER_1),
                player2ShotCount = shotCounts.getValue(Player.PLAYER_2),
                player1Fleet = boardOf(Player.PLAYER_1).fleet,
                player2Fleet = boardOf(Player.PLAYER_2).fleet,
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
}

/** Why [placement] cannot join the fleet on [board], or null if it can. */
private fun rejectionOfPlacement(
    placement: ShipPlacement,
    board: Board,
): String? =
    "invalid placement: $placement"
        .takeUnless { isValidPlacement(placement, board.fleet, board.remainingShipSizes) }
