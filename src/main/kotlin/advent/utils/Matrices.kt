package advent.utils

fun List<List<Double>>.rref() = this.rref(0.0, Double::div, Double::times, Double::minus)

fun rrefRational(matrix: List<List<Rational>>) =
  matrix.rref(Rational.of(0, 1), Rational::div, Rational::times, Rational::minus)

fun <T : Number> List<List<T>>.rref(
  zero: T,
  div: (T, T) -> T,
  times: (T, T) -> T,
  minus: (T, T) -> T
): List<List<T>> {
  if (this.all { line -> line.all { it == zero } }) return this

  val output = mutableListOf<MutableList<T>>()
  this.forEach { output.add(it.toMutableList()) }
  val width = this.first().size
  val height = this.size

  var lead = 0
  for (r in 0 until height) {
    if (width <= lead) break

    var pivotRow = r
    while (output[pivotRow][lead] == zero) {
      pivotRow++
      if (pivotRow == height) {
        pivotRow = r
        lead++
        if (lead == width) return output
      }
    }

    // Swap the pivot row to here.
    val temp = output[pivotRow]
    output[pivotRow] = output[r]
    output[r] = temp

    // Normalize the pivot row to have a leading 1.
    val pivotValue = output[r][lead]
    if (pivotValue != zero) {
      for (c in 0 until width) {
        output[r][c] = div(output[r][c], pivotValue)
      }
    }

    // Add multiples of this row to each other row to end up with a 0 in this place.
    for (i in 0 until height) {
      if (i != r) {
        val factor = output[i][lead]
        if (factor != zero) {
          for (c in 0 until width) {
            output[i][c] = minus(output[i][c], times(factor, output[r][c]))
          }
        }
      }
    }

    lead++
  }

  return output
}