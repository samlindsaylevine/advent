package advent.year2026.day6

import advent.utils.Point
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class LightingGridTest {

  @Test
  fun `reference input -- middle element -- is 6`() {
    val manual = """
      7-8
      6-9,8
      1-4,6
      5-7,6,2
      9-2,4
      3-1
      8-3
    """.trimIndent()
    val grid = LightingGrid(manual)

    val middle = grid.middleId()

    assertThat(middle).isEqualTo(6)
  }

  @Test
  fun `oriented -- reference example -- has light 7 at 10,22`() {
    val manual = """
      7-8
      6-9,8
      1-4,6
      5-7,6,2
      9-2,4
      3-1
      8-3
    """.trimIndent()
    val grid = LightingGrid(manual)

    val oriented = grid.oriented(
      mapOf(
        1 to Point(11, 20),
        2 to Point(10, 22),
        3 to Point(12, 20)
      )
    )

    assertThat(oriented[7]).isEqualTo(Point(12, 22))
  }
}