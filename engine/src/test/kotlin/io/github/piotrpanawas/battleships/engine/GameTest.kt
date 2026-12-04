package io.github.piotrpanawas.battleships.engine

import jd.mg.ships.tournament.api.Bot
import jd.mg.ships.tournament.api.Direction
import jd.mg.ships.tournament.api.Position
import jd.mg.ships.tournament.api.ShipPlacement
import jd.mg.ships.tournament.api.ShotResult
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatExceptionOfType
import org.assertj.core.api.Assertions.assertThatIllegalStateException
import org.junit.jupiter.api.Test
import java.time.Clock
import kotlin.random.Random

/** `Random(seed).nextBoolean()` is true for this seed. */
private const val PLAYER_1_STARTS = 3

/** `Random(seed).nextBoolean()` is false for this seed. */
private const val PLAYER_2_STARTS = 1

class GameTest {
    /** Differs from [validFleet], so that shooting at the wrong board changes the results. */
    private val transposedFleet = validFleet.map { it.transposed() }

    private val allPositions = List(100) { Position(it % 10, it / 10) }

    /** Player 1 hits on every turn, player 2 misses on every turn. */
    private val winner = ScriptedBot(validFleet, targetsIn(transposedFleet))
    private val loser = ScriptedBot(transposedFleet, allPositions - targetsIn(validFleet).toSet())
    private val events = mutableListOf<GameEvent>()

    private fun ShipPlacement.transposed() =
        ShipPlacement(
            size,
            Position(position.y, position.x),
            if (direction == Direction.HORIZONTAL) Direction.VERTICAL else Direction.HORIZONTAL,
        )

    private fun targetsIn(fleet: List<ShipPlacement>) = fleet.flatMap { it.positions() }

    private fun game(
        seed: Int = PLAYER_1_STARTS,
        player1: Bot = winner,
        player2: Bot = loser,
        clock: Clock = ManualClock(),
    ) = Game(player1, player2, Random(seed), clock, events::add)

    private fun shotsFired() = events.filterIsInstance<GameEvent.ShotFired>()

    private fun shotsFiredBy(player: Player) = shotsFired().filter { it.player == player }.map { it.shot }

    @Test
    fun `events are both fleets, then the shots, then one game over`() {
        val result = game().play()

        assertThat(events.take(20)).containsExactlyElementsOf(
            validFleet.map { GameEvent.ShipPlaced(Player.PLAYER_1, it) } +
                transposedFleet.map { GameEvent.ShipPlaced(Player.PLAYER_2, it) },
        )
        assertThat(events.drop(20).dropLast(1)).isNotEmpty().allMatch { it is GameEvent.ShotFired }
        assertThat(events.last()).isEqualTo(GameEvent.GameOver(result))
    }

    @Test
    fun `each placement call gets the accepted ships and the remaining sizes, in any size order`() {
        val smallestFirst = validFleet.reversed()
        val bot = ScriptedBot(smallestFirst, targetsIn(transposedFleet))

        game(player1 = bot).play()

        assertThat(bot.placementRequests).containsExactlyElementsOf(
            smallestFirst.indices.map { placed ->
                smallestFirst.take(placed) to validFleet.map { it.size }.dropLast(placed)
            },
        )
    }

    @Test
    fun `random can draw player 1 as the first shooter`() {
        game(PLAYER_1_STARTS).play()

        assertThat(shotsFired().first().player).isEqualTo(Player.PLAYER_1)
    }

    @Test
    fun `random can draw player 2 as the first shooter`() {
        game(PLAYER_2_STARTS).play()

        assertThat(shotsFired().first().player).isEqualTo(Player.PLAYER_2)
    }

    @Test
    fun `turns alternate after miss, hit and sunk alike`() {
        game().play()

        assertThat(shotsFired().map { it.shot.result }).contains(ShotResult.MISS, ShotResult.HIT, ShotResult.SUNK)
        assertThat(shotsFired().zipWithNext()).allMatch { (shot, next) -> shot.player != next.player }
    }

    @Test
    fun `shots are resolved against the other player's board`() {
        game().play()

        assertThat(shotsFiredBy(Player.PLAYER_1)).noneMatch { it.result == ShotResult.MISS }
        assertThat(shotsFiredBy(Player.PLAYER_1).mapNotNull { it.sunkShip })
            .containsExactlyElementsOf(transposedFleet)
        assertThat(shotsFiredBy(Player.PLAYER_2)).allMatch { it.result == ShotResult.MISS }
    }

    @Test
    fun `each bot is offered only the positions it has not shot yet`() {
        game().play()

        listOf(winner to Player.PLAYER_1, loser to Player.PLAYER_2).forEach { (bot, player) ->
            val fired = shotsFiredBy(player).map { it.position }
            assertThat(bot.offeredPositions).hasSameSizeAs(fired)
            bot.offeredPositions.forEachIndexed { turn, offered ->
                assertThat(offered).containsExactlyInAnyOrderElementsOf(allPositions - fired.take(turn).toSet())
            }
        }
    }

    @Test
    fun `shooter learns the result of every shot, the last one included`() {
        game().play()

        assertThat(winner.results).containsExactlyElementsOf(shotsFiredBy(Player.PLAYER_1))
        assertThat(loser.results).containsExactlyElementsOf(shotsFiredBy(Player.PLAYER_2))
    }

    @Test
    fun `game ends with the last sunk ship and reports counts and fleets`() {
        val result = game(PLAYER_1_STARTS).play()

        val hits = targetsIn(transposedFleet).size
        assertThat(result).isEqualTo(GameResult(Player.PLAYER_1, hits, hits - 1, validFleet, transposedFleet))
        assertThat(shotsFiredBy(Player.PLAYER_1)).hasSize(hits)
        assertThat(shotsFiredBy(Player.PLAYER_2)).hasSize(hits - 1)
    }

    @Test
    fun `player 2 can win`() {
        val result = game(PLAYER_1_STARTS, player1 = loser, player2 = winner).play()

        // The bots swap seats, so the fleets swap too.
        val hits = targetsIn(transposedFleet).size
        assertThat(result).isEqualTo(GameResult(Player.PLAYER_2, hits, hits, transposedFleet, validFleet))
    }

    private val offBoard = Position(10, 0)

    private fun rejectionsOf(player: Player) =
        events
            .filterIsInstance<GameEvent.MoveRejected>()
            .filter { it.player == player }

    private fun forfeit() = events.filterIsInstance<GameEvent.Forfeited>().single()

    @Test
    fun `an invalid placement is retried by the same player with the same lists`() {
        val bot = ScriptedBot(listOf(validFleet[0], validFleet[0]) + validFleet.drop(1), targetsIn(transposedFleet))

        val result = game(player1 = bot).play()

        assertThat(bot.placementRequests[2]).isEqualTo(bot.placementRequests[1])
        assertThat(result.player1Fleet).isEqualTo(validFleet)
        assertThat(rejectionsOf(Player.PLAYER_1).single().reason).contains("invalid placement")
    }

    @Test
    fun `three invalid placements in a row forfeit with only the accepted ships`() {
        val overlapping = ScriptedBot(List(4) { validFleet[0] }, emptyList())

        val result = game(player1 = overlapping).play()

        assertThat(result).isEqualTo(GameResult(Player.PLAYER_2, 0, 0, validFleet.take(1), emptyList()))
        assertThat(forfeit().player).isEqualTo(Player.PLAYER_1)
        assertThat(events.last()).isEqualTo(GameEvent.GameOver(result))
    }

    @Test
    fun `repeated and off-board shots are retried without passing the turn`() {
        val targets = targetsIn(transposedFleet)
        val bot = ScriptedBot(validFleet, listOf(targets[0], targets[0], offBoard) + targets.drop(1))

        game(player1 = bot).play()

        assertThat(rejectionsOf(Player.PLAYER_1)).hasSize(2)
        assertThat(shotsFired().zipWithNext()).allMatch { (shot, next) -> shot.player != next.player }
    }

    @Test
    fun `three invalid shots in a row forfeit, counting only valid shots`() {
        val repeating = ScriptedBot(validFleet, List(4) { Position(0, 0) })

        val result = game(player1 = repeating).play()

        assertThat(result).isEqualTo(GameResult(Player.PLAYER_2, 1, 1, validFleet, transposedFleet))
    }

    @Test
    fun `a valid move resets the count of invalid moves`() {
        val targets = targetsIn(transposedFleet)
        val bot =
            ScriptedBot(validFleet, listOf(offBoard, offBoard, targets[0], offBoard, offBoard) + targets.drop(1))

        val result = game(player1 = bot).play()

        assertThat(result.winner).isEqualTo(Player.PLAYER_1)
        assertThat(events).noneMatch { it is GameEvent.Forfeited }
    }

    @Test
    fun `an exception from placeShip is an invalid move`() {
        // A scripted bot that runs out of ships or shots throws on every further call.
        val result = game(player1 = ScriptedBot(emptyList(), emptyList())).play()

        assertThat(result.winner).isEqualTo(Player.PLAYER_2)
        assertThat(rejectionsOf(Player.PLAYER_1)).hasSize(3)
        assertThat(rejectionsOf(Player.PLAYER_1).first().reason).contains("NoSuchElementException")
    }

    @Test
    fun `an exception from chooseShot is an invalid move`() {
        val result = game(player1 = ScriptedBot(validFleet, emptyList())).play()

        assertThat(result.winner).isEqualTo(Player.PLAYER_2)
        assertThat(rejectionsOf(Player.PLAYER_1)).hasSize(3)
    }

    private fun botShootingWith(shoot: () -> Position) =
        object : Bot by winner {
            override fun chooseShot(availablePositions: List<Position>): Position = shoot()
        }

    @Test
    fun `an unfinished bot method is an invalid move`() {
        val unfinished = botShootingWith { TODO() }

        val result = game(player1 = unfinished).play()

        assertThat(result.winner).isEqualTo(Player.PLAYER_2)
        assertThat(rejectionsOf(Player.PLAYER_1)).hasSize(3)
        assertThat(rejectionsOf(Player.PLAYER_1).first().reason).contains("NotImplementedError")
    }

    @Test
    fun `a stack overflow in a bot is an invalid move`() {
        val recursing = botShootingWith { throw StackOverflowError() }

        val result = game(player1 = recursing).play()

        assertThat(result.winner).isEqualTo(Player.PLAYER_2)
        assertThat(rejectionsOf(Player.PLAYER_1)).hasSize(3)
    }

    @Test
    fun `running out of memory is not blamed on the bot`() {
        val exhausting = botShootingWith { throw OutOfMemoryError() }

        assertThatExceptionOfType(OutOfMemoryError::class.java).isThrownBy { game(player1 = exhausting).play() }
        assertThat(rejectionsOf(Player.PLAYER_1)).isEmpty()
    }

    @Test
    fun `a move taking exactly the time limit is accepted`() {
        val clock = ManualClock()
        val slow = DelayedBot(winner, clock, placementMillis = 500, shotMillis = 500)

        val result = game(player1 = slow, clock = clock).play()

        assertThat(result.winner).isEqualTo(Player.PLAYER_1)
    }

    @Test
    fun `a placement over the time limit forfeits at once and is not accepted`() {
        val clock = ManualClock()
        val slow = DelayedBot(winner, clock, placementMillis = 501)

        val result = game(player1 = slow, clock = clock).play()

        assertThat(result).isEqualTo(GameResult(Player.PLAYER_2, 0, 0, emptyList(), emptyList()))
        assertThat(forfeit().reason).contains("501 ms")
    }

    @Test
    fun `a shot over the time limit forfeits at once and is not counted`() {
        val clock = ManualClock()
        val slow = DelayedBot(loser, clock, shotMillis = 501)

        val result = game(player2 = slow, clock = clock).play()

        assertThat(result.winner).isEqualTo(Player.PLAYER_1)
        assertThat(result.player2ShotCount).isZero()
        assertThat(rejectionsOf(Player.PLAYER_2)).isEmpty()
    }

    @Test
    fun `changing the lists a bot gets changes nothing`() {
        val tampering =
            object : Bot by winner {
                override fun placeShip(
                    ownFleet: List<ShipPlacement>,
                    remainingShipSizes: List<Int>,
                ): ShipPlacement {
                    val placement = winner.placeShip(ownFleet.toList(), remainingShipSizes.toList())
                    (ownFleet as MutableList<ShipPlacement>).clear()
                    (remainingShipSizes as MutableList<Int>).clear()
                    return placement
                }
            }

        val result = game(player1 = tampering).play()

        assertThat(result.player1Fleet).isEqualTo(validFleet)
        assertThat(events).noneMatch { it is GameEvent.MoveRejected }
    }

    @Test
    fun `a game cannot be played twice`() {
        val game = game()
        game.play()

        assertThatIllegalStateException().isThrownBy { game.play() }
    }
}
