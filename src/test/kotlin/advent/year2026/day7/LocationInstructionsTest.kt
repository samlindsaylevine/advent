package advent.year2026.day7

import advent.utils.Point
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class LocationInstructionsTest {

  @Test
  fun `shovel location -- reference input -- 10185,13797`() {
    val input = """
      A is at 10606,13707
      B is +17,-161 from A
      C is -91,+60 from D
      E is at 10379,13888
      G is +0,-0 from H
      SHOVEL is between F and C
      F is at 9960,13817
      D is between E and B
    """.trimIndent()
    val instructions = LocationInstructions(input)

    val location = instructions.getLocation("SHOVEL")

    assertThat(location).isEqualTo(Point(10185, 13797))
  }
}