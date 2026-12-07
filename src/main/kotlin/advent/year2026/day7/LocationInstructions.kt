package advent.year2026.day7

import advent.meta.readInput
import advent.utils.Point
import advent.year2020.day14.substringBetween

class LocationInstructions(val instructions: Map<String, LocationInstruction>) {
  private val locationCache = mutableMapOf<String, Point>()

  constructor(input: String) : this(
    input.trim().lines()
      .map(LocationInstruction::parse)
      .associateBy { it.locationName }
  )

  fun getLocation(locationName: String): Point =
    locationCache.getOrPut(locationName) {
      val instruction = instructions[locationName] ?: throw IllegalArgumentException("No instruction for $locationName")
      instruction.calculate(this)
    }
}

sealed class LocationInstruction(val locationName: String) {
  companion object {
    fun parse(input: String): LocationInstruction {
      val locationName = input.substringBefore(" is")
      return when {
        input.contains("at") -> LocatedAt(locationName, input.substringAfter("at ").parsedToPoint())
        input.contains("from") -> LocatedOffsetFrom(
          locationName, input.substringAfter("from "),
          input.substringBetween("is ", " from").parsedToPoint()
        )

        input.contains("between") -> LocatedBetween(
          locationName, input.substringBetween("between ", " and"),
          input.substringAfter("and ")
        )

        else -> throw IllegalArgumentException("Can't parse $input")
      }
    }

    private fun String.parsedToPoint(): Point {
      val plussesRemoved = this.replace("+", "")
      return Point(
        plussesRemoved.substringBefore(",").toInt(),
        plussesRemoved.substringAfter(",").toInt()
      )
    }
  }

  abstract fun calculate(instructions: LocationInstructions): Point
}

class LocatedAt(locationName: String, val location: Point) : LocationInstruction(locationName) {
  override fun calculate(instructions: LocationInstructions) = location
}

class LocatedOffsetFrom(locationName: String, val referredLocation: String, val offset: Point) :
  LocationInstruction(locationName) {
  override fun calculate(instructions: LocationInstructions) = instructions.getLocation(referredLocation) + offset
}

class LocatedBetween(locationName: String, val firstReferredLocation: String, val secondReferredLocation: String) :
  LocationInstruction(locationName) {
  override fun calculate(instructions: LocationInstructions) =
    (instructions.getLocation(firstReferredLocation) + instructions.getLocation(secondReferredLocation)) / 2
}

fun main() {
  val instructions = LocationInstructions(readInput())

  val location = instructions.getLocation("SHOVEL")
  println("${location.x},${location.y}")
}