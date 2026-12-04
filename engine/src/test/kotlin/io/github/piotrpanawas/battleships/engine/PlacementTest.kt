package io.github.piotrpanawas.battleships.engine

import jd.mg.ships.tournament.api.ShipPlacement
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class PlacementTest {
    private val allSizes = listOf(5, 4, 4, 3, 3, 3, 2, 2, 2, 2)

    private fun isValid(
        placement: ShipPlacement,
        vararg accepted: ShipPlacement,
    ) = isValidPlacement(placement, accepted.toList(), allSizes)

    @Test
    fun `ship touching each board edge is valid`() {
        assertThat(
            listOf(horizontal(3, 0, 5), horizontal(3, 7, 5), vertical(3, 5, 0), vertical(3, 5, 7)),
        ).allMatch { isValid(it) }
    }

    @Test
    fun `ship one position past each board edge is invalid`() {
        assertThat(
            listOf(horizontal(3, -1, 5), horizontal(3, 8, 5), vertical(3, 5, -1), vertical(3, 5, 8)),
        ).noneMatch { isValid(it) }
    }

    @Test
    fun `ship starting off the board across its direction is invalid`() {
        assertThat(
            listOf(horizontal(3, 0, -1), horizontal(3, 0, 10), vertical(3, -1, 0), vertical(3, 10, 0)),
        ).noneMatch { isValid(it) }
    }

    @Test
    fun `huge coordinates do not overflow into a valid placement`() {
        assertThat(isValid(horizontal(3, Int.MAX_VALUE, 0))).isFalse()
        assertThat(isValid(vertical(3, 0, Int.MAX_VALUE))).isFalse()
    }

    @Test
    fun `overlapping ship is invalid`() {
        assertThat(isValid(vertical(3, 3, 2), horizontal(4, 2, 3))).isFalse()
    }

    @Test
    fun `ship sharing an edge with an accepted ship is invalid`() {
        val accepted = horizontal(3, 3, 3)
        val neighbours = listOf(horizontal(2, 3, 2), horizontal(2, 3, 4), horizontal(2, 1, 3), horizontal(2, 6, 3))

        assertThat(neighbours).noneMatch { isValid(it, accepted) }
    }

    @Test
    fun `ship touching an accepted ship at a corner is valid`() {
        val accepted = horizontal(3, 3, 3)
        val diagonal = listOf(horizontal(2, 1, 2), horizontal(2, 6, 2), horizontal(2, 1, 4), horizontal(2, 6, 4))

        assertThat(diagonal).allMatch { isValid(it, accepted) }
    }

    @Test
    fun `size that is not part of the fleet is invalid`() {
        assertThat(listOf(horizontal(0, 0, 0), horizontal(1, 0, 0), horizontal(6, 0, 0))).noneMatch { isValid(it) }
    }

    @Test
    fun `size that is no longer remaining is invalid`() {
        assertThat(isValidPlacement(horizontal(2, 0, 0), emptyList(), listOf(5, 3))).isFalse()
    }

    @Test
    fun `non-positive size is invalid even if listed as remaining`() {
        assertThat(isValidPlacement(horizontal(0, 0, 0), emptyList(), listOf(0))).isFalse()
        assertThat(isValidPlacement(horizontal(-1, 0, 0), emptyList(), listOf(-1))).isFalse()
    }
}
