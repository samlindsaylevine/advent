package advent.year2026.day6

import advent.meta.readInput
import advent.utils.Point
import kotlin.math.sqrt

/**
 * --- Day 6: Obscured Airfield ---
 * Visibility from the storms is so bad that you don't even notice the towering control tower until you're almost right
 * next to it. Although there haven't been any planes in or out recently, an entire delivery of pixie dust is still
 * here from one of the last planes that made it in. Since it's not a very safe substance to handle, the Elves shoo you
 * away while they transfer it to the train.
 * Because no planes are flying, the airfield staff are taking this opportunity to install a completely new airfield
 * lighting system. The lighting system is a large, square grid of lights; each light is connected to the orthogonally
 * (not diagonally) adjacent lights by wires.
 * There's just one problem: the lighting system is currently all tangled up, and the Elves are having trouble
 * untangling it. Fortunately, it comes with an instruction manual (your puzzle input) which describes which lights are
 * connected to which other lights.
 * For example, suppose you had the following instruction manual:
 * 7-8
 * 6-9,8
 * 1-4,6
 * 5-7,6,2
 * 9-2,4
 * 3-1
 * 8-3
 *
 * Each line of text contains the ID of a light, a dash, and then a comma-separated list of other light IDs that the
 * first light is connected to. So, the line 7-8 means "light 7 is connected to light 8", while the line 5-7,6,2 means
 * "light 5 is connected to light 7, light 6, and light 2" (but says nothing about whether lights 7, 6, or 2 are
 * connected with each other). Connections aren't directional; 1-2 means the same thing as 2-1.
 * Visually, the above example unfolds into the following shape:
 * 4--9--2
 * |  |  |
 * 1--6--5
 * |  |  |
 * 3--8--7
 *
 * To begin, the Elves would like to know the ID of the light which is exactly in the middle of the grid. In the above
 * example, the ID of the light in the middle of the grid is 6.
 * Analyze the wire connections described in the instruction manual. What is the ID of the light which is exactly in
 * the middle of the grid?
 *
 * --- Part Two ---
 * Based on your analysis, the Elves start to untangle the giant grid of lights and wires. Directly connected lights
 * are all the same distance apart, and the wires neatly form squares with lights at the corners. However, they quickly
 * realize a new problem: they don't know the correct orientation for the grid!
 * Fortunately, the lighting system also comes with a method that can be used to set up the grid in exactly the correct
 * orientation by putting the lights with IDs 1, 2, and 3 at specific coordinates:
 *
 * The light with ID 1 goes at coordinates 47,30.
 * The light with ID 2 goes at coordinates 29,59.
 * The light with ID 3 goes at coordinates 56,35.
 *
 * After flipping and rotating the grid appropriately to line up those lights at the necessary positions, the lighting
 * system is correctly oriented.
 * In the above example, if you were to instead place the light with ID 1 at 11,20, place the light with ID 2 at 10,22,
 * and place the light with ID 3 at 12,20, then the light with ID 7 would end up at coordinates 12,22. (This example
 * uses much smaller coordinates for light IDs 1, 2, and 3 because it unfolds into a much smaller shape than your
 * actual input. Your actual input should use the three coordinates in the list above.)
 * Once the lighting system is correctly positioned, what are the coordinates of the light with ID 2026?
 *
 */
class LightingGrid(lines: List<LightingGridLine>) {
  constructor(manual: String) : this(manual.trim().lines().map(::LightingGridLine))

  private val connections: Map<Int, Set<Int>> by lazy {
    val result = mutableMapOf<Int, MutableSet<Int>>()

    fun addToResult(from: Int, to: Int) {
      if (!result.containsKey(from)) {
        result[from] = mutableSetOf()
      }
      result[from]?.add(to)
    }

    lines.forEach { line ->
      line.to.forEach {
        addToResult(line.from, it)
        addToResult(it, line.from)
      }
    }

    result
  }

  private fun getConnections(id: Int) = connections[id] ?: emptySet()

  private val width = sqrt(connections.size.toDouble()).toInt()

  fun middleId(): Int {
    val center = Point((width - 1) / 2, (width - 1) / 2)
    val result = grid()[center]
    return result
      ?: throw IllegalStateException("Missing grid element $center")
  }

  private fun grid(): Map<Point, Int> {
    val output = mutableMapOf<Point, Int>()

    val upperLeftEntry = connections.asIterable()
      .first { it.value.size == 2 }
    val (firstNeighbor, secondNeighbor) = upperLeftEntry.value.toList()
    output[Point(0, 0)] = upperLeftEntry.key;
    output[Point(1, 0)] = firstNeighbor;
    output[Point(0, 1)] = secondNeighbor;

    fun existingValue(x: Int, y: Int) = output[Point(x, y)]!!

    for (i in 2 until width) {
      for (x in 1 until i) {
        val y = i - x
        val value = (getConnections(existingValue(x - 1, y))
          .intersect(getConnections(existingValue(x, y - 1)))
                - existingValue(x - 1, y - 1))
          .first()
        output[Point(x, y)] = value
      }
      output[Point(0, i)] = (getConnections(existingValue(0, i - 1)) -
              existingValue(0, i - 2) -
              existingValue(1, i - 1)).first()
      output[Point(i, 0)] = (getConnections(existingValue(i - 1, 0)) -
              existingValue(i - 2, 0) -
              existingValue(i - 1, 1)).first()
    }
    for (i in 1 until width) {
      for (x in i until width) {
        val y = width - 1 + i - x
        val value = (getConnections(existingValue(x - 1, y))
          .intersect(getConnections(existingValue(x, y - 1)))
                - existingValue(x - 1, y - 1))
          .first()
        output[Point(x, y)] = value
      }
    }

    return output;
  }

  fun oriented(fixedPoints: Map<Int, Point>): Map<Int, Point> {
    val (firstValue, firstPosition) = fixedPoints.asIterable().first()

    val grid: Map<Int, Point> = grid().asSequence().associate { it.value to it.key }

    val possibilities = sequenceOf(grid, grid.reflected())
      .flatMap { g -> sequenceOf(g, g.rotated(), g.rotated().rotated(), g.rotated().rotated().rotated()) }
      .map { g -> g.translatedToFit(firstValue, firstPosition) }

    return possibilities.first { g ->
      fixedPoints.all { (value, position) -> g[value] == position }
    }
  }

  private fun Map<Int, Point>.reflected(): Map<Int, Point> =
    this.mapValues { (_, point) -> Point(width - point.x - 1, point.y) }

  private fun Map<Int, Point>.rotated() =
    this.mapValues { (_, point) -> Point(width - 1 - point.y, point.x) }

  private fun Map<Int, Point>.translated(vector: Point) =
    this.mapValues { (_, point) -> point + vector }

  private fun Map<Int, Point>.translatedToFit(value: Int, position: Point): Map<Int, Point> {
    val existing = this[value] ?: throw IllegalArgumentException("Not containing $value")
    return this.translated(position - existing)
  }
}

class LightingGridLine(val from: Int, val to: List<Int>) {
  constructor(line: String) : this(
    line.substringBefore("-").toInt(),
    line.substringAfter("-").split(",").map(String::toInt)
  )
}

fun main() {
  val input = readInput()
  val grid = LightingGrid(input)

  println(grid.middleId())
  val oriented = grid.oriented(
    mapOf(
      1 to Point(47, 30),
      2 to Point(29, 59),
      3 to Point(56, 35)
    )
  )
  println(oriented[2026])
}