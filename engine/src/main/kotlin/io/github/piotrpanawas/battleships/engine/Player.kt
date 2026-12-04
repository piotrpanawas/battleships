package io.github.piotrpanawas.battleships.engine

/** One of the two players of a game, told apart by seat. */
public enum class Player {
    PLAYER_1,
    PLAYER_2,
}

/** The other player of the game. */
internal fun Player.opponent(): Player =
    when (this) {
        Player.PLAYER_1 -> Player.PLAYER_2
        Player.PLAYER_2 -> Player.PLAYER_1
    }
