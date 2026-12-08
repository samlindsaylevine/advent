package advent.year2026.day8

import advent.meta.readInput
import advent.utils.findCycle

class PassPassword(val seed: String) {
  // This is an infinite sequence of the generated characters.
  private fun letters(): Sequence<Char> = sequence {
    var string = seed
    var step = 1
    var index = 0
    while (true) {
      if (index < string.length) {
        yield(string[index])
        index++
      } else {
        string += string.substring(step - 1, 2 * step - 1).reversed()
        step++
      }
    }
  }

  fun getPassword(start: Int, length: Int) =
    letters().drop(start - 1).take(length).joinToString(separator = "")

  fun getPasswordLong(startOffset: Int, length: Int): String {
    val index = 100000000000000L + startOffset
    // This doesn't actually work, we don't find a correct cycle.
    val cycle = letters().findCycle(minPeriod = 6, maxPeriod = 40_000, printEvery = 1000)
      ?: throw IllegalStateException("No cycle found")
    println(cycle)
    return (index until index + length).map { cycle[it] }.joinToString(separator = "")
  }
}

fun main() {
  val input = readInput()
  val seed = input.lines().first().substringAfterLast(" ")
  val start = input.lines()[1].substringAfterLast(" ").toInt()
  val length = input.lines()[2].substringAfterLast(" ").toInt()

  val password = PassPassword(seed)
  println(password.getPassword(start, length))
}