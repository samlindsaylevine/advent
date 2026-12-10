package advent.year2026.day10

import advent.meta.readInput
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

  fun separateInstructionCount(): Int = robots
    .map { stepsAwayFromShelter[it] ?: throw IllegalArgumentException("Can't calculate distance for robot $it") }
    .sum()
}

fun main() {
  val product = readInput()
    .split("\n\n")
    .map(RobotRegion::parse)
    .map(RobotRegion::separateInstructionCount)
    .map(Int::toLong)
    .reduce(Long::times)

  println(product)
}