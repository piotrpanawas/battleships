package io.github.piotrpanawas.battleships.app

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatIllegalArgumentException
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import kotlin.random.Random

class SeedTest {
    private fun Random.sample() = List(5) { nextLong() }

    private fun GameRandoms.samples() = listOf(engine.sample(), player1.sample(), player2.sample())

    @Test
    fun `--seed gives the seed`() {
        assertThat(parseSeed(listOf("--seed", "42")) { 7 }).isEqualTo(42)
        assertThat(parseSeed(listOf("--seed", "-42")) { 7 }).isEqualTo(-42)
    }

    @Test
    fun `no arguments draw a random seed`() {
        assertThat(parseSeed(emptyList()) { 7 }).isEqualTo(7)
    }

    @ParameterizedTest
    @ValueSource(strings = ["--seed", "--seed abc", "--seed 1.5", "--sed 42", "42", "--seed 42 extra"])
    fun `malformed arguments are rejected`(commandLine: String) {
        assertThatIllegalArgumentException().isThrownBy { parseSeed(commandLine.split(" ")) { 7 } }
    }

    @Test
    fun `the same seed derives the same randoms`() {
        assertThat(GameRandoms.from(42).samples()).isEqualTo(GameRandoms.from(42).samples())
    }

    @Test
    fun `the engine and each bot get separate randoms`() {
        assertThat(GameRandoms.from(42).samples()).doesNotHaveDuplicates()
    }

    @Test
    fun `different seeds derive different randoms`() {
        assertThat(GameRandoms.from(42).samples()).isNotEqualTo(GameRandoms.from(43).samples())
    }
}
