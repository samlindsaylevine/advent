package advent.year2026.day10

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class RobotRegionTest {
  @Test
  fun `separateInstructionCount -- first reference example -- 28`() {
    val input = """
      ###################
      #@#...#@....#@....#
      #.#.#.#.###.#.#####
      #...#.#.#.#.#.#...#
      #.#####.#.#.#.#.#.#
      #....S#...#S#...#S#
      ###################
    """.trimIndent()
    val region = RobotRegion.parse(input)

    val product = region.separateInstructionCount()

    assertThat(product).isEqualTo(28)
  }

  @Test
  fun `separateInstructionCount -- second reference example -- 36`() {
    val input = """
      #########################
      #@..#.#@....#@..#.#@....#
      #.###.#.#####.#.#.#####.#
      #.....#.#...#.#.#.#.#...#
      #####.#.#.###.###.#.#.###
      #....S#....S#....S#....S#
      #########################
    """.trimIndent()
    val region = RobotRegion.parse(input)

    val product = region.separateInstructionCount()

    assertThat(product).isEqualTo(36)
  }

  @Test
  fun `separateInstructionCount -- third reference example -- 48`() {
    val input = """
      #########################
      #@..#...#@....#.#@......#
      #.#.#.#.#.#####.#.#.#####
      #.#...#.#.#.....#.#.....#
      #.#######.#.###.#.#####.#
      #...#...#.#...#.#.#...#.#
      #.#.#.###.###.#.#.###.#.#
      #.#....S#.....#S#...#..S#
      #########################
    """.trimIndent()
    val region = RobotRegion.parse(input)

    val product = region.separateInstructionCount()

    assertThat(product).isEqualTo(48)
  }
}