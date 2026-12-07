package advent.year2026.day7

import advent.meta.readInput
import advent.utils.LinearEquation
import advent.utils.LinearSystemOfEquations
import advent.utils.LinearVariable
import advent.utils.LinearVariable.Companion.times
import advent.utils.Point
import advent.year2020.day14.substringBetween

class LocationInstructions(val instructions: List<LocationInstruction>) {

  constructor(input: String) : this(
    input.trim().lines()
      .map(LocationInstruction::parse)
  )

  fun getLocation(locationName: String): Point {
    val system = LinearSystemOfEquations(instructions.flatMap { it.asLinearEquations().toList() })
    val solution = system.solve()
    val xResult = solution["$locationName.x"]
    val yResult = solution["$locationName.y"]
    if (xResult == null || yResult == null) throw IllegalStateException("Couldn't find a solution for $locationName")

    return Point(xResult.toInt(), yResult.toInt())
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

  // Two linear equations, one for X value and one for Y.
  abstract fun asLinearEquations(): Pair<LinearEquation, LinearEquation>
}

class LocatedAt(locationName: String, val location: Point) : LocationInstruction(locationName) {
  override fun asLinearEquations() =
    (LinearVariable("$locationName.x") equals location.x) to
            (LinearVariable("$locationName.y") equals location.y)
}

class LocatedOffsetFrom(locationName: String, val referredLocation: String, val offset: Point) :
  LocationInstruction(locationName) {
  override fun asLinearEquations() =
    (LinearVariable("$locationName.x") - LinearVariable("$referredLocation.x") equals offset.x) to
            (LinearVariable("$locationName.y") - LinearVariable("$referredLocation.y") equals offset.y)
}

class LocatedBetween(locationName: String, val firstReferredLocation: String, val secondReferredLocation: String) :
  LocationInstruction(locationName) {
  override fun asLinearEquations() =
    (LinearVariable("$firstReferredLocation.x") + LinearVariable("$secondReferredLocation.x") - 2 * LinearVariable("$locationName.x") equals 0) to
            (LinearVariable("$firstReferredLocation.y") + LinearVariable("$secondReferredLocation.y") - 2 * LinearVariable(
              "$locationName.y"
            ) equals 0)
}

fun main() {
  val instructions = LocationInstructions(readInput())

  val location = instructions.getLocation("SHOVEL")
  println("${location.x},${location.y}")

  val xLocation = instructions.getLocation("X")
  println("${xLocation.x},${xLocation.y}")
}