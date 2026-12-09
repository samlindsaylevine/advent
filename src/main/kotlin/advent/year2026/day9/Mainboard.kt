package advent.year2026.day9

import advent.meta.readInput
import advent.utils.Point

class Mainboard(
  // We'll define positive Y to be downwards.
  val tiles: Map<Point, MainboardTile>,
  val width: Int,
  val height: Int
) {
  companion object {
    fun parse(input: String): Mainboard {
      val lines = input.trim().lines()
      val width = lines.first().length
      val height = lines.size
      val tiles = lines.flatMapIndexed { y, line ->
        line.mapIndexed { x, c -> Point(x, y) to MainboardTile.parse(c) }
      }.toMap()
      return Mainboard(tiles, width, height)
    }
  }

  override fun toString() = (0 until height).joinToString(separator = "\n") { y ->
    (0 until width).joinToString(separator = "") { x -> tiles[Point(x, y)]?.char?.toString() ?: " " }
  }

  fun printingTime(): Long = tiles.entries.sumOf { (position, tile) ->
    (1 + position.y + 1000 * position.x).toLong() * tile.printTime
  }

  fun deduced(): Mainboard {
    val newTiles = tiles.toMutableMap()
    val considering = newTiles.map { it.key }.toMutableSet()

    while (!considering.isEmpty()) {
      val point = considering.first()
      considering.remove(point)

      if (newTiles[point] == MainboardTile.DamagedTrace) {
        val deduction = deduceTrace(point, newTiles)
        if (deduction != null) {
          newTiles[point] = deduction
          considering.addAll(point.adjacentNeighbors)
        }
      }
    }

    return Mainboard(newTiles, width = this.width, height = this.height)
  }

  private fun deduceTrace(point: Point, tiles: Map<Point, MainboardTile>): MainboardTile? {
    val neighbors = point.adjacentNeighbors

    val obstructedNeighbors = neighbors.filter { n ->
      val delta = point - n
      val tile = tiles[n]
      tile == null || (tile != MainboardTile.DamagedTrace && delta !in tile.connectedNeighbors)
    }.map { it - point }
    val connectedNeighbors = neighbors.filter { n ->
      val delta = point - n
      val tile = tiles[n]
      tile != null && delta in tile.connectedNeighbors
    }.map { it - point }

    if (connectedNeighbors.size == 2) {
      return MainboardTile.traceCandidates.first { it.connectedNeighbors.containsAll(connectedNeighbors) }
    }
    if (obstructedNeighbors.size == 2) {
      return MainboardTile.traceCandidates.first { (it.connectedNeighbors intersect obstructedNeighbors.toSet()).isEmpty() }
    }

    return null
  }

  operator fun contains(point: Point) = (point.x in 0 until width) && (point.y in 0 until height)
}

enum class MainboardTile(
  val char: Char,
  val isTraceCandidate: Boolean = true,
  val connectedNeighbors: Set<Point> = emptySet(),
  val printTime: Int = 0
) {
  Obstruction('#', isTraceCandidate = false),
  DamagedTrace('.', isTraceCandidate = false),
  VerticalTrace(
    '|',
    connectedNeighbors = setOf(Point(0, 1), Point(0, -1)),
    printTime = 2
  ),
  HorizontalTrace(
    '-',
    connectedNeighbors = setOf(Point(1, 0), Point(-1, 0)),
    printTime = 3
  ),
  FTrace(
    'F',
    connectedNeighbors = setOf(Point(1, 0), Point(0, 1)),
    printTime = 5
  ),
  SevenTrace(
    '7',
    connectedNeighbors = setOf(Point(-1, 0), Point(0, 1)),
    printTime = 7
  ),
  LTrace(
    'L',
    connectedNeighbors = setOf(Point(0, -1), Point(1, 0)),
    printTime = 11
  ),
  JTrace(
    'J',
    connectedNeighbors = setOf(Point(-1, 0), Point(0, -1)),
    printTime = 13
  );

  companion object {
    private val byChar = entries.associateBy { it.char }
    fun parse(char: Char) = byChar[char] ?: throw IllegalStateException("Unrecognized tile $char")
    val traceCandidates = entries.filter { it.isTraceCandidate }
  }
}

fun main() {
  val mainboard = Mainboard.parse(readInput())

  println(mainboard.deduced().printingTime())
}