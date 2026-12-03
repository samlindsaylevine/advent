package advent.year2026.day3

import advent.meta.readInput
import advent.utils.Point
import advent.utils.pairs

/**
 * --- Day 3: Foggy Forest ---
 * The train comes to a stop in a large, misty forest. The Elves are here for petrichor, and they need the highest
 * quality petrichor possible. The best petrichor comes from natural forests, but the Elves are having trouble
 * remembering whether this part of the forest is natural or artificial.
 * The local afforestation protocols call for trees in artificial forests to be somewhat evenly spaced, causing them to
 * sometimes appear in predictable arrangements. Even if the forest has been left unattended for a while, these
 * predictable arrangements can sometimes still be detected.
 * That's where you come in. The Elves hand you a map of all of the trees in the area (your puzzle input).
 * The map is a grid where each position either contains a tree (#) or just ground (.). Your job is to count the number
 * of times that four trees occur exactly at the four corners of a grid-aligned square.
 * For example, each of these small maps contains one square:
 * #...#
 * .....
 * .....
 * .....
 * #...#
 *
 * .#..#
 * .....
 * .....
 * .#..#
 * .....
 *
 * .....
 * .....
 * .##..
 * .##..
 * .....
 *
 * #.###
 * .##.#
 * ##.##
 * .#.#.
 * .##.#
 *
 * These maps each contain two squares:
 * #..#
 * .##.
 * .##.
 * #..#
 *
 * #...#
 * .....
 * ..#.#
 * .....
 * #.#.#
 *
 * #...#..
 * .......
 * ..#...#
 * .......
 * #...#..
 * .......
 * ..#...#
 *
 * .##..
 * .##.#
 * .....
 * #.##.
 * ..##.
 *
 * This map contains 5 squares (four small and one large):
 * #.#.#
 * .....
 * #.#.#
 * .....
 * #.#.#
 *
 * This map contains 30 squares:
 * #####
 * #####
 * #####
 * #####
 * #####
 *
 * Analyze your map of all the trees in the area. How many squares does the map contain?
 *
 * --- Part Two ---
 * As you're finishing your analysis, one of the Elves points out that the local afforestation protocols don't actually
 * require that the trees be planted in a grid-aligned way. The resulting squares might be rotated!
 * Your job is once again to count squares, but now, you'll need to include squares at any rotation. For example, these
 * maps each contain one square:
 * #...#
 * .....
 * .....
 * .....
 * #...#
 *
 * .#...
 * ....#
 * .....
 * #....
 * ...#.
 *
 * ..#..
 * .....
 * #...#
 * .....
 * ..#..
 *
 * ....#..
 * .......
 * #......
 * .......
 * ......#
 * .......
 * ..#....
 *
 * These maps each contain 6 squares (four small squares, a medium square, and a large square):
 * #..#..#
 * .......
 * .......
 * #..#..#
 * .......
 * .......
 * #..#..#
 *
 * ..#....
 * ....#..
 * .#....#
 * ...#...
 * #....#.
 * ..#....
 * ....#..
 *
 * This map contains 5 squares:
 * #.###
 * .##.#
 * ##.##
 * .#.#.
 * .##.#
 *
 * This map contains 196 squares:
 * #######
 * #######
 * #######
 * #######
 * #######
 * #######
 * #######
 *
 * Analyze your map again. Allowing for rotated squares, how many squares does the map contain?
 *
 */
data class ForestMap(val trees: Set<Point>) {
  constructor(input: String) : this(
    input.trim().lines()
      .flatMapIndexed { y, line ->
        line.flatMapIndexed { x, char ->
          if (char == '#') listOf(Point(x, y)) else emptyList()
        }
      }.toSet()
  )

  fun countSquares(requireOrthogonal: Boolean = true): Int = trees.toList().pairs()
    .filter { (first, second) -> first.comesBefore(second) }
    .count { (first, second) -> first.makesSquareWith(second, requireOrthogonal) }

  private fun Point.comesBefore(other: Point): Boolean =
    this.y < other.y || ((this.y == other.y) && (this.x < other.x))

  private fun Point.makesSquareWith(other: Point, requireOrthogonal: Boolean): Boolean {
    val delta = other - this
    val orthogonalityOk = !requireOrthogonal || delta.x == 0 || delta.y == 0;
    return orthogonalityOk &&
            (this.makesSquareWith(other, delta.rotatedRight()) ||
                    this.makesSquareWith(other, delta.rotatedLeft()))
  }

  private fun Point.makesSquareWith(other: Point, offset: Point): Boolean {
    val fromThis = this + offset
    val fromOther = other + offset
    return trees.contains(fromThis) && trees.contains(fromOther) &&
            // Put in some ordering checks to ensure not double-counting any squares.
            this.comesBefore(fromThis) && this.comesBefore(fromOther) && other.comesBefore(fromThis)
  }

  private fun Point.rotatedRight() = Point(this.y, -this.x)
  private fun Point.rotatedLeft() = Point(-this.y, this.x)
}

fun main() {
  val map = ForestMap(readInput())

  println(map.countSquares(requireOrthogonal = true))
  println(map.countSquares(requireOrthogonal = false))
}