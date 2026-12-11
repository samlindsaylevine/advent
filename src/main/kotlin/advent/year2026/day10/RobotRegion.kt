package advent.year2026.day10

import advent.meta.readInput
import advent.utils.AStarPathFinder
import advent.utils.GraphEdge
import advent.utils.Point

class RobotRegion(val robots: Set<Point>, val shelters: Set<Point>, val crystals: Set<Point>) {
  companion object {
    fun parse(input: String): RobotRegion {
      val pointToChar = input.lines().flatMapIndexed { y, line ->
        line.mapIndexed { x, c -> Point(x, y) to c }
      }
      val robots = pointToChar.filter { it.second == '@' }.map { it.first }.toSet()
      val shelters = pointToChar.filter { it.second == 'S' }.map { it.first }.toSet()
      val crystals = pointToChar.filter { it.second == '#' }.map { it.first }.toSet()
      return RobotRegion(robots, shelters, crystals)
    }
  }

  private val stepsAwayFromShelter: Map<Point, Int> by lazy {
    val output = mutableMapOf<Point, Int>()

    val working = mutableListOf<Pair<Point, Int>>()
    shelters.forEach { working.add(it to 0) }

    while (working.isNotEmpty()) {
      val (location, value) = working.removeFirst()
      output[location] = value
      location.adjacentNeighbors.filter { it !in crystals }
        .forEach {
          val existing = output[it]
          if (existing == null || existing > value + 1) {
            working.add(it to value + 1)
          }
        }
    }

    output
  }

  fun separateInstructionCount(): Int = robots.sumOf {
    stepsAwayFromShelter[it] ?: throw IllegalArgumentException("Can't calculate distance for robot $it")
  }

  fun broadcastInstructionCount(): Int {
    val initialPositions = robots.toList()
    fun allRobotsInShelter(robots: List<Point>) = robots.all { it in shelters }
    fun furthestRobotDistance(robots: List<Point>) = robots.maxOf {
      stepsAwayFromShelter[it] ?: throw IllegalArgumentException(
        "Can't calculate steps away for point $it" +
                ""
      )
    }

    fun nextPositions(robots: List<Point>) = Point(0, 0).adjacentNeighbors.map { instruction ->
      positionsAfterReceivingInstruction(robots, instruction)
    }

    fun nextEdges(robots: List<Point>) = nextPositions(robots).map { GraphEdge(it, 1) }

    val path = AStarPathFinder().findShortestPathToCondition(
      start = initialPositions,
      reachedGoal = ::allRobotsInShelter,
      neighbors = ::nextEdges,
      heuristic = ::furthestRobotDistance
    )

    if (path == null) throw IllegalStateException("Robots can't reach shelter")

    return path.size - 1
  }

  private fun positionsAfterReceivingInstruction(robotPositions: List<Point>, instruction: Point) =
    robotPositions.map { positionAfterReceivingInstruction(it, instruction) }

  private fun positionAfterReceivingInstruction(robotPosition: Point, instruction: Point): Point {
    val target = robotPosition + instruction
    return if (target in crystals) robotPosition else target
  }
}

fun main() {
  val regions = readInput()
    .split("\n\n")
    .map(RobotRegion::parse)

  val separateProduct =
    regions
      .map(RobotRegion::separateInstructionCount)
      .map(Int::toLong)
      .reduce(Long::times)

  println(separateProduct)

  val broadcastProduct =
    regions
      .map(RobotRegion::broadcastInstructionCount)
      .map(Int::toLong)
      .reduce(Long::times)

  println(broadcastProduct)
}