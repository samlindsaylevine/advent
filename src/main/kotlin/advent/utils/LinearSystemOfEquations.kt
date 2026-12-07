package advent.utils

class LinearSystemOfEquations(val equations: List<LinearEquation> = emptyList()) {
  fun solve(): Map<String, Rational> {
    val variables: List<String> = equations.flatMap { it.coefficients.map { coeff -> coeff.key.name } }
      .distinct()
      .sorted()
    val matrix: List<List<Rational>> = equations.map { it.toMatrixLine(variables) }

    return rrefRational(matrix)
      .mapNotNull { it.toSolutionEntry(variables) }
      .toMap()
  }
}

private fun LinearEquation.toMatrixLine(variables: List<String>): List<Rational> {
  val coefficientEntries = (0 until variables.size).map { i ->
    val variableName = variables[i]
    Rational.of(coefficients[LinearVariable(variableName)] ?: 0)
  }
  return coefficientEntries + Rational.of(constant)
}

private fun List<Rational>.toSolutionEntry(variables: List<String>): kotlin.Pair<String, Rational>? {
  if (this.dropLast(1).count { it != Rational.of(0) } == 1) {
    val index = this.indexOf(Rational.of(1))
    return variables[index] to this.last()
  } else {
    return null
  }
}

data class LinearVariable(val name: String) {
  operator fun times(coefficient: Int) = LinearEquation(mapOf(this to coefficient), 0)
  infix fun equals(constant: Int) = LinearEquation(mapOf(this to 1), constant)
  operator fun minus(other: LinearVariable) = LinearEquation(mapOf(this to 1, other to -1), 0)
  operator fun plus(other: LinearVariable) = LinearEquation(mapOf(this to 1, other to 1), 0)

  companion object {
    operator fun Int.times(variable: LinearVariable) = variable * this
  }
}

// c1 * x1 + c2 * x2 + ... + cn * xn = k
data class LinearEquation(val coefficients: Map<LinearVariable, Int>, val constant: Int) {
  infix fun equals(newConstant: Int) = this.copy(constant = newConstant)
  operator fun plus(other: LinearEquation) =
    LinearEquation(this.coefficients + other.coefficients, this.constant + other.constant)

  operator fun minus(other: LinearEquation) =
    LinearEquation(
      this.coefficients + other.coefficients.mapValues { (_, value) -> -value },
      this.constant - other.constant
    )
}