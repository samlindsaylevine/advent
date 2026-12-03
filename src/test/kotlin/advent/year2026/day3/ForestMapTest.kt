package advent.year2026.day3

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class ForestMapTest {
  @ParameterizedTest
  @CsvSource(
    """'
#...#
.....
.....
.....
#...#
    '""",
    """'
.#..#
.....
.....
.#..#
.....
    '""",
    """'
.....
.....
.##..
.##..
.....
    '""",
    """'
#.###
.##.#
##.##
.#.#.
.##.#
    '"""
  )
  fun `countSquares -- reference inputs with one square -- 1`(input: String) {
    val map = ForestMap(input)

    val count = map.countSquares()

    assertThat(count).isEqualTo(1)
  }

  @ParameterizedTest
  @CsvSource(
    """'
#..#
.##.
.##.
#..#
    '""",
    """'
#...#
.....
..#.#
.....
#.#.#
    '""",
    """'
#...#..
.......
..#...#
.......
#...#..
.......
..#...#
    '""",
    """'
.##..
.##.#
.....
#.##.
..##.
    '"""
  )
  fun `countSquares -- reference inputs with two squares -- 2`(input: String) {
    val map = ForestMap(input)

    val count = map.countSquares()

    assertThat(count).isEqualTo(2)
  }

  @Test
  fun `countSquares -- reference input with 5 squares -- 5`() {
    val input = """
      #.#.#
      .....
      #.#.#
      .....
      #.#.#
    """.trimIndent()
    val map = ForestMap(input)

    val count = map.countSquares()

    assertThat(count).isEqualTo(5)
  }

  @Test
  fun `countSquares -- reference input with 30 squares -- 30`() {
    val input = """
      #####
      #####
      #####
      #####
      #####
    """.trimIndent()
    val map = ForestMap(input)

    val count = map.countSquares()

    assertThat(count).isEqualTo(30)
  }

  @ParameterizedTest
  @CsvSource(
    """'
#...#
.....
.....
.....
#...#
    '""",
    """'
.#...
....#
.....
#....
...#.
    '""",
    """'
.#...
....#
.....
#....
...#.
    '""",
    """'
....#..
.......
#......
.......
......#
.......
..#....
    '"""
  )
  fun `countSquares -- non orthogonal, reference inputs with one square -- 1`(input: String) {
    val map = ForestMap(input)

    val count = map.countSquares(requireOrthogonal = false)

    assertThat(count).isEqualTo(1)
  }

  @ParameterizedTest
  @CsvSource(
    """'
#..#..#
.......
.......
#..#..#
.......
.......
#..#..#
    '""",
    """'
..#....
....#..
.#....#
...#...
#....#.
..#....
....#..
    '"""
  )
  fun `countSquares -- non orthogonal, reference inputs with 6 squares -- 6`(input: String) {
    val map = ForestMap(input)

    val count = map.countSquares(requireOrthogonal = false)

    assertThat(count).isEqualTo(6)
  }

  @Test
  fun `countSquares -- non orthogonal, reference input with 5 squares -- 5`() {
    val input = """
      #.###
      .##.#
      ##.##
      .#.#.
      .##.#
    """.trimIndent()
    val map = ForestMap(input)

    val count = map.countSquares(requireOrthogonal = false)

    assertThat(count).isEqualTo(5)
  }

  @Test
  fun `countSquares -- non orthogonal, reference input with 196 squares -- 196`() {
    val input = """
      #######
      #######
      #######
      #######
      #######
      #######
      #######
    """.trimIndent()
    val map = ForestMap(input)

    val count = map.countSquares(requireOrthogonal = false)

    assertThat(count).isEqualTo(196)
  }
}