package io.github.piotrpanawas.battleships.engine

import jd.mg.ships.tournament.api.Bot
import jd.mg.ships.tournament.api.Direction
import jd.mg.ships.tournament.api.Position
import jd.mg.ships.tournament.api.ShipPlacement
import jd.mg.ships.tournament.api.ShotResult
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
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
    ) = Game(player1, player2, Random(seed), Clock.systemUTC(), events::add)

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

    @Test
    fun `invalid placement throws, naming the player and the placement`() {
        val overlapping = ScriptedBot(listOf(horizontal(5, 0, 0), horizontal(4, 0, 0)), emptyList())

        assertThatIllegalArgumentException()
            .isThrownBy { game(player2 = overlapping).play() }
            .withMessageContaining("PLAYER_2")
            .withMessageContaining(horizontal(4, 0, 0).toString())
    }

    @Test
    fun `repeated shot throws, naming the player and the position`() {
        val repeating = ScriptedBot(validFleet, listOf(Position(0, 0), Position(0, 0)))

        assertThatIllegalArgumentException()
            .isThrownBy { game(player1 = repeating).play() }
            .withMessageContaining("PLAYER_1")
            .withMessageContaining(Position(0, 0).toString())
    }

    @Test
    fun `shot off the board throws, naming the player and the position`() {
        val offBoard = ScriptedBot(transposedFleet, listOf(Position(10, 0)))

        assertThatIllegalArgumentException()
            .isThrownBy { game(player2 = offBoard).play() }
            .withMessageContaining("PLAYER_2")
            .withMessageContaining(Position(10, 0).toString())
    }

    @Test
    fun `changing the offered positions does not make a repeated shot valid`() {
        val tampering =
            object : Bot by ScriptedBot(validFleet, emptyList()) {
                override fun chooseShot(availablePositions: List<Position>): Position {
                    val offered = availablePositions as MutableList<Position>
                    if (Position(0, 0) !in offered) offered.add(Position(0, 0))
                    return Position(0, 0)
                }
            }

        assertThatIllegalArgumentException()
            .isThrownBy { game(player1 = tampering).play() }
            .withMessageContaining("PLAYER_1")
    }

    @Test
    fun `a game cannot be played twice`() {
        val game = game()
        game.play()

        assertThatIllegalStateException().isThrownBy { game.play() }
    }
}
