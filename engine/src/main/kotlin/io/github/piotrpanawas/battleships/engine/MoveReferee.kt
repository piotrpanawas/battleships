package io.github.piotrpanawas.battleships.engine

import java.time.Clock
import java.time.Duration

private val MOVE_TIME_LIMIT = Duration.ofMillis(500)
private const val MAX_CONSECUTIVE_INVALID_MOVES = 3

/** Enforces the move limits: times every move on [clock] and reports rejected ones to [listener]. */
internal class MoveReferee(
    private val clock: Clock,
    private val listener: GameListener,
) {
    /**
     * Asks [player] for a move until it gives a valid one, for which [rejectionOf] returns null.
     * Returning resets the count of invalid moves, as only a valid move leaves the loop.
     *
     * Throws [Forfeit] when [player] breaks a limit.
     */
    fun <T : Any> requestMove(
        player: Player,
        ask: () -> T,
        rejectionOf: (T) -> String?,
    ): T {
        repeat(MAX_CONSECUTIVE_INVALID_MOVES) {
            val answer = askWithinTimeLimit(player, ask)
            val rejection =
                answer.fold(onSuccess = rejectionOf, onFailure = { "the bot threw $it" })
                    ?: return answer.getOrThrow()
            listener.onEvent(GameEvent.MoveRejected(player, rejection))
        }
        throw Forfeit(player, "$MAX_CONSECUTIVE_INVALID_MOVES invalid moves in a row")
    }

    /**
     * Anything a bot throws is an invalid move, errors such as [StackOverflowError] or [NotImplementedError]
     * included. [OutOfMemoryError] propagates, as the memory is shared and the bot may not be at fault.
     */
    @Suppress("TooGenericExceptionCaught")
    private fun <T> askWithinTimeLimit(
        player: Player,
        ask: () -> T,
    ): Result<T> {
        val start = clock.instant()
        val answer =
            try {
                Result.success(ask())
            } catch (e: OutOfMemoryError) {
                throw e
            } catch (e: Throwable) {
                Result.failure(e)
            }
        val elapsed = Duration.between(start, clock.instant())
        if (elapsed > MOVE_TIME_LIMIT) throw Forfeit(player, "a move took ${elapsed.toMillis()} ms")
        return answer
    }
}

/** Ends the game from wherever a limit is broken. Not an error, so it records no stack trace. */
internal class Forfeit(
    val loser: Player,
    val reason: String,
) : RuntimeException(reason, null, false, false)
