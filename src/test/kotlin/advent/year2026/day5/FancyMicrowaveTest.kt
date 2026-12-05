package advent.year2026.day5

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class FancyMicrowaveTest {

  @Test
  fun `sumReachable -- reference microwave -- 4268`() {
    val input = "[9] [*9] [/2] [1->9] [oct] [bksp]"
    val microwave = FancyMicrowave(input)

    val sum = microwave.sumReachable(3)

    assertThat(sum).isEqualTo(4268)
  }

  @Test
  fun `sumReachableSafely -- reference microwave -- 35332647`() {
    val input = "[9] [*9] [/2] [1->9] [oct] [bksp]"
    val microwave = FancyMicrowave(input)

    val sum = microwave.sumReachableSafely()

    assertThat(sum).isEqualTo(35332647)
  }
}