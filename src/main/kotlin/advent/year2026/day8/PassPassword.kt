package advent.year2026.day8

import advent.meta.readInput
import kotlin.math.floor
import kotlin.math.sqrt

class PassPassword(val seed: String) {
  fun getPassword(start: Long, length: Int) = (start until start + length)
    .map { it - 1 }
    .map(::getChar)
    .joinToString(separator = "")

  private tailrec fun getChar(position: Long): Char {
    if (position < seed.length) return seed[position.toInt()]

    val offset = position - seed.length
    val (triangleRow, triangleOffset) = triangleNumber(offset)

    val thisCharWasCopiedFrom = triangleRow + triangleRow - triangleOffset
    return getChar(thisCharWasCopiedFrom)
  }
}

// Given a number, returns which triangle number it belongs to and its index within that row, i.e.
// 0
// 1 2
// 3 4 5
// 6 7 8 9
// etc,
// so an input of 7 would return (3, 1).
fun triangleNumber(number: Long): Pair<Long, Long> {
  // The first number in row r is r^2/2 + r/2. So, if
  // r^2/2 + r/2 = x, then
  // r^2 + r - 2x = 0
  // r = (-1 +/- sqrt (1 + 8x))/2
  val row = floor((-1 + sqrt(1 + 8 * number.toDouble())) / 2).toLong()

  val rowFirstIndex = (row * row + row) / 2
  return row to (number - rowFirstIndex)
}

fun main() {
  val input = readInput()
  val seed = input.lines().first().substringAfterLast(" ")
  val start = input.lines()[1].substringAfterLast(" ").toLong()
  val length = input.lines()[2].substringAfterLast(" ").toInt()

  val password = PassPassword(seed)
  println(password.getPassword(start, length))
  println(password.getPassword(100000000000000L + start, length))
}