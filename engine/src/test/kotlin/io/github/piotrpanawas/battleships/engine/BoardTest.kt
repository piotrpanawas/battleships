package io.github.piotrpanawas.battleships.engine

import jd.mg.ships.tournament.api.Direction
import jd.mg.ships.tournament.api.Position
import jd.mg.ships.tournament.api.ShipPlacement
import jd.mg.ships.tournament.api.Shot
import jd.mg.ships.tournament.api.ShotResult
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
import org.assertj.core.api.Assertions.assertThatIllegalStateException
import org.junit.jupiter.api.Test

class BoardTest {
    private fun boardWithFleet() = Board().apply { validFleet.forEach(::place) }

    private fun ShipPlacement.positions() =
        List(size) {
            if (direction == Direction.HORIZONTAL) {
                Position(position.x + it, position.y)
            } else {
                Position(position.x, position.y + it)
            }
        }

    @Test
    fun `accepted ships use up the remaining sizes one at a time`() {
        val board = Board()
        assertThat(board.remainingShipSizes).containsExactly(5, 4, 4, 3, 3, 3, 2, 2, 2, 2)

        board.place(horizontal(4, 0, 0))

        assertThat(board.fleet).containsExactly(horizontal(4, 0, 0))
        assertThat(board.remainingShipSizes).containsExactly(5, 4, 3, 3, 3, 2, 2, 2, 2)
        assertThat(board.hasValidFleet).isFalse()
    }

    @Test
    fun `fleet is valid once no sizes remain`() {
        val board = boardWithFleet()

        assertThat(board.hasValidFleet).isTrue()
        assertThat(board.remainingShipSizes).isEmpty()
        assertThat(board.fleet).containsExactlyElementsOf(validFleet)
    }

    @Test
    fun `invalid placement is rejected and leaves the board unchanged`() {
        val board = Board().apply { place(horizontal(5, 0, 0)) }

        assertThatIllegalArgumentException().isThrownBy { board.place(horizontal(4, 0, 1)) }
        assertThat(board.fleet).containsExactly(horizontal(5, 0, 0))
        assertThat(board.remainingShipSizes).hasSize(9)
    }

    @Test
    fun `fifth ship of size 2 is rejected`() {
        val board = Board()
        listOf(0, 3, 6, 8).forEach { board.place(horizontal(2, it, 0)) }

        assertThatIllegalArgumentException().isThrownBy { board.place(horizontal(2, 0, 2)) }
    }

    @Test
    fun `shot at water is a miss`() {
        val shot = boardWithFleet().shoot(Position(9, 0))

        assertThat(shot).isEqualTo(Shot(Position(9, 0), ShotResult.MISS))
    }

    @Test
    fun `shot at a ship that stays afloat is a hit`() {
        val shot = boardWithFleet().shoot(Position(1, 0))

        assertThat(shot).isEqualTo(Shot(Position(1, 0), ShotResult.HIT))
    }

    @Test
    fun `last hit on a horizontal ship sinks it and reveals its placement`() {
        val board = boardWithFleet()
        // Hit out of order: the sinking shot is not the ship's end.
        listOf(4, 0, 1, 3).forEach { board.shoot(Position(it, 0)) }

        val shot = board.shoot(Position(2, 0))

        assertThat(shot).isEqualTo(Shot(Position(2, 0), ShotResult.SUNK, horizontal(5, 0, 0)))
    }

    @Test
    fun `last hit on a vertical ship sinks it and reveals its placement`() {
        val board = boardWithFleet()
        board.shoot(Position(9, 8))

        val shot = board.shoot(Position(9, 9))

        assertThat(shot).isEqualTo(Shot(Position(9, 9), ShotResult.SUNK, vertical(2, 9, 8)))
    }

    @Test
    fun `all ships are sunk only after the last hit`() {
        val board = boardWithFleet()
        val targets = validFleet.flatMap { it.positions() }

        targets.dropLast(1).forEach { board.shoot(it) }
        assertThat(board.allShipsSunk).isFalse()

        board.shoot(targets.last())
        assertThat(board.allShipsSunk).isTrue()
    }

    @Test
    fun `board without ships does not count as sunk`() {
        assertThat(Board().allShipsSunk).isFalse()
    }

    @Test
    fun `shot before the fleet is valid is rejected`() {
        val board = Board().apply { place(horizontal(5, 0, 0)) }

        assertThatIllegalStateException().isThrownBy { board.shoot(Position(0, 0)) }
    }

    @Test
    fun `shooting the same position twice is rejected`() {
        val board = boardWithFleet()
        board.shoot(Position(0, 0))
        board.shoot(Position(9, 0))

        assertThatIllegalArgumentException().isThrownBy { board.shoot(Position(0, 0)) }
        assertThatIllegalArgumentException().isThrownBy { board.shoot(Position(9, 0)) }
    }

    @Test
    fun `shot off the board is rejected`() {
        val board = boardWithFleet()

        listOf(Position(-1, 0), Position(10, 0), Position(0, -1), Position(0, 10)).forEach {
            assertThatIllegalArgumentException().isThrownBy { board.shoot(it) }
        }
    }

    @Test
    fun `available positions are the whole board in row-major order`() {
        val positions = boardWithFleet().availablePositions

        assertThat(positions).hasSize(100).doesNotHaveDuplicates()
        assertThat(positions.take(2)).containsExactly(Position(0, 0), Position(1, 0))
        assertThat(positions.last()).isEqualTo(Position(9, 9))
    }

    @Test
    fun `available positions shrink by the shot position`() {
        val board = boardWithFleet()
        val before = board.availablePositions

        board.shoot(Position(3, 7))

        assertThat(board.availablePositions).containsExactlyElementsOf(before - Position(3, 7))
        assertThat(before).hasSize(100)
    }
}
