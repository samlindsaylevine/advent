package advent.utils

import advent.utils.LinearVariable.Companion.times
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class LinearSystemOfEquationsTest {

  @Test
  fun `solution -- simple system -- integer values`() {
    val x = LinearVariable("x")
    val y = LinearVariable("y")
    val system = LinearSystemOfEquations(
      listOf(
        7 * x + 2 * y equals 24,
        8 * x + 2 * y equals 30
      )
    )

    val solution = system.solve()

    assertThat(solution[x.name]).isEqualTo(Rational.of(6))
    assertThat(solution[y.name]).isEqualTo(Rational.of(-9))
  }
}