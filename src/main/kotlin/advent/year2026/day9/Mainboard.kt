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

    var steps = 0
  }

  private val targetLoopLength = (width * height) - tiles.count { it.value == MainboardTile.Obstruction }

  override fun toString() = (0 until height).joinToString(separator = "\n") { y ->
    (0 until width).joinToString(separator = "") { x -> tiles[Point(x, y)]?.char?.toString() ?: " " }
  }

  fun printingTime(): Long = tiles.entries.sumOf { (position, tile) ->
    (1 + position.y + 1000 * position.x).toLong() * tile.printTime
  }

  fun deduced() = deducedReturningAddedPoints().first

  private fun deducedReturningAddedPoints(startByConsidering: Set<Point> = tiles.keys): Pair<Mainboard, Set<Point>> {
    val newTiles = tiles.toMutableMap()
    val considering = startByConsidering.toMutableSet()
    val added = mutableSetOf<Point>()

    while (!considering.isEmpty()) {
      val point = considering.first()
      considering.remove(point)

      if (newTiles[point] == MainboardTile.DamagedTrace) {
        val deduction = possibleTraces(point, newTiles)
        if (deduction.size == 1) {
          newTiles[point] = deduction.first()
          added.add(point)
          considering.addAll(point.adjacentNeighbors)
        }
      }
    }

    return Mainboard(newTiles, width = this.width, height = this.height) to added
  }


  // Returns the board filled in to have a single closed loop, or null if this is impossible.
  fun withSingleClosedLoop(): Mainboard? = this.deduced().findWithClosedLoop(
    Point(1, 0),
    Point(0, 0),
    Point(0, 0),
    1
  )

  private fun findWithClosedLoop(
    current: Point,
    previous: Point,
    start: Point,
    tileCountSoFar: Int
  ): Mainboard? {
    var previousTarget = previous
    var target = current
    var tile = tiles[current]
    var newTileCount = tileCountSoFar

    steps++
    if (steps % 100 == 0) println(steps)

    while (tile != MainboardTile.DamagedTrace) {
      if (tile == null || tile == MainboardTile.Obstruction) {
        throw IllegalStateException("Shouldn't be at a non-trace; $tile at $current")
      }
      if (target == start) {
        return if (newTileCount == targetLoopLength) this else null
      }

      val deltaToPrevious = previousTarget - target
      val nextStep = tile.connectedNeighbors.first { it != deltaToPrevious }

      previousTarget = target
      target += nextStep
      newTileCount++

      tile = tiles[target]
    }

    val possibilities = possibleTraces(target, tiles)
    return possibilities.parallelStream()
      .map { possibility ->
        val newTiles = tiles.toMutableMap()
        newTiles[target] = possibility
        val deltaToPrevious = previousTarget - target
        val nextStep = possibility.connectedNeighbors.first { it != deltaToPrevious }
        val (possibleBoard, deducedPoints) = Mainboard(newTiles, width = this.width, height = this.height)
          .deducedReturningAddedPoints(startByConsidering = target.adjacentNeighbors)
        if (possibleBoard.hasUnplaceableTraces()) null else {
          val loopSize = deducedPoints.firstNotNullOfOrNull { loopLengthStartingAt(it) }
          when (loopSize) {
            null -> possibleBoard.findWithClosedLoop(target + nextStep, target, start, newTileCount + 1)
            targetLoopLength -> possibleBoard
            else -> null
          }
        }
      }
      .filter { it != null }
      .findFirst()
      .orElse(null)
  }

  private fun hasUnplaceableTraces() = tiles.any { (location, tile) ->
    tile == MainboardTile.DamagedTrace && possibleTraces(location, tiles).isEmpty()
  }

  // Returns the length of the loop starting at the given point, or null if there is no loop there at all.
  private fun loopLengthStartingAt(point: Point): Int? {
    val tile = tiles[point]
    if (tile == null || tile.connectedNeighbors.isEmpty()) return null
    return loopLength(tile.connectedNeighbors.first() + point, point, point, 1)
  }

  private tailrec fun loopLength(
    current: Point,
    previous: Point,
    start: Point,
    tileCountSoFar: Int
  ): Int? {
    if (current == start) return tileCountSoFar
    val deltaToPrevious = previous - current
    val tile = tiles[current]
    if (tile == null || tile.connectedNeighbors.isEmpty()) return null
    val nextStep = tile.connectedNeighbors.first { it != deltaToPrevious }
    return loopLength(current + nextStep, current, start, tileCountSoFar + 1)
  }

  private fun possibleTraces(point: Point, tiles: Map<Point, MainboardTile>): List<MainboardTile> {
    val neighbors = point.adjacentNeighbors

    val obstructedNeighbors = neighbors.filter { n ->
      val delta = point - n
      val tile = tiles[n]
      tile == null || (tile != MainboardTile.DamagedTrace && delta !in tile.connectedNeighbors)
    }.map { it - point }.toSet()
    val connectedNeighbors = neighbors.filter { n ->
      val delta = point - n
      val tile = tiles[n]
      tile != null && delta in tile.connectedNeighbors
    }.map { it - point }

    return MainboardTile.traceCandidates.filter {
      it.connectedNeighbors.containsAll(connectedNeighbors) && (it.connectedNeighbors intersect obstructedNeighbors).isEmpty()
    }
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
  try {
    val deduced = mainboard.deduced()
    println(deduced.printingTime())
    println(mainboard.withSingleClosedLoop()?.printingTime())
  } catch (e: Error) {
    e.printStackTrace()
  }
}