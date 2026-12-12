package advent.year2026.day11

import advent.meta.readInput
import advent.year2020.day14.substringBetween
import java.math.BigInteger

class LogisticsSoftware(val instructions: List<LogisticsInstruction>) {
  constructor(input: String) : this(
    input.trim().lines()
      .map(LogisticsInstruction::parse)
  )

  fun apply(input: Long) = instructions.fold(input) { acc, instruction -> instruction.calculate(acc) }
  fun countInputs(output: Long): Int {
    val ranges = instructions.fold(listOf(BigIntegerRange.AllLongs)) { ranges, instruction ->
      println(ranges.size)
      ranges.flatMap {
        instruction.transform(it)
      }
    }
    val outputBig = output.toBigInteger()
    return ranges.count { it.contains(outputBig) }
  }
}

sealed class LogisticsInstruction(val offset: Long, val negate: Boolean) {
  companion object {
    fun parse(input: String): LogisticsInstruction = when {
      input.contains("<") -> {
        val (offset, negate) = offsetAndNegate(input.substringBetween("= ", " if"))
        val condition = input.substringAfter("< ").toLong()
        IfLesserInstruction(offset, negate, condition)
      }

      input.contains(">") -> {
        val (offset, negate) = offsetAndNegate(input.substringBetween("= ", " if"))
        val condition = input.substringAfter("> ").toLong()
        IfGreaterInstruction(offset, negate, condition)
      }

      else -> {
        val (offset, negate) = offsetAndNegate(input.substringAfter("= "))
        UnconditionalInstruction(offset, negate)
      }
    }

    private fun offsetAndNegate(partBetweenEqualsAndIf: String): Pair<Long, Boolean> {
      val negate = partBetweenEqualsAndIf.contains("- acc")
      val numberPart = if (negate) partBetweenEqualsAndIf.substringBefore(" -")
      else partBetweenEqualsAndIf.substringAfter("+ ")
      return numberPart.toLong() to negate
    }
  }

  abstract fun conditionCheck(input: Long): Boolean
  abstract fun transform(range: BigIntegerRange): List<BigIntegerRange>

  val offsetBig = offset.toBigInteger()

  protected fun shiftAndFlip(range: BigIntegerRange) = if (negate)
    BigIntegerRange(
      minInclusive = offsetBig - range.maxExclusive + BigInteger.valueOf(1),
      maxExclusive = offsetBig - range.minInclusive + BigInteger.valueOf(1)
    ) else
    BigIntegerRange(minInclusive = offsetBig + range.minInclusive, maxExclusive = offsetBig + range.maxExclusive)


  fun calculate(input: Long): Long = if (conditionCheck(input)) offset + (if (negate) -1 else 1) * input else input
}

class UnconditionalInstruction(offset: Long, negate: Boolean) : LogisticsInstruction(offset, negate) {
  override fun conditionCheck(input: Long) = true
  override fun transform(range: BigIntegerRange) = listOf(
    shiftAndFlip(range)
  )
}

class IfLesserInstruction(offset: Long, negate: Boolean, val condition: Long) : LogisticsInstruction(offset, negate) {
  private val bigCondition = condition.toBigInteger()

  override fun conditionCheck(input: Long) = input < condition
  override fun transform(range: BigIntegerRange) = listOf(
    shiftAndFlip(range.lessThanPart(bigCondition)),
    range.greaterThanOrEqualPart(bigCondition)
  ).filter { !it.isEmpty() }
}

class IfGreaterInstruction(offset: Long, negate: Boolean, val condition: Long) : LogisticsInstruction(offset, negate) {
  private val bigCondition = condition.toBigInteger()

  override fun conditionCheck(input: Long) = input > condition
  override fun transform(range: BigIntegerRange) = listOf(
    range.lessThanOrEqualPart(bigCondition),
    shiftAndFlip(range.greaterThanPart(bigCondition))
  ).filter { !it.isEmpty() }
}

class BigIntegerRange(val minInclusive: BigInteger, val maxExclusive: BigInteger) {
  companion object {
    val AllLongs = BigIntegerRange(Long.MIN_VALUE.toBigInteger(), Long.MAX_VALUE.toBigInteger())
    val Empty = BigIntegerRange(BigInteger.ZERO, BigInteger.ZERO)
  }

  fun isEmpty() = maxExclusive <= minInclusive

  // Returns the subrange of this range that is less than the provided number.
  fun lessThanPart(number: BigInteger) = when {
    number <= minInclusive -> Empty
    number >= maxExclusive -> this
    else -> BigIntegerRange(minInclusive, number)
  }

  fun lessThanOrEqualPart(number: BigInteger) = this.lessThanPart(number + BigInteger.ONE)
  fun greaterThanPart(number: BigInteger) = when {
    number >= maxExclusive - BigInteger.ONE -> Empty
    number <= minInclusive - BigInteger.ONE -> this
    else -> BigIntegerRange(number + BigInteger.ONE, maxExclusive)
  }

  fun greaterThanOrEqualPart(number: BigInteger) = this.greaterThanPart(number - BigInteger.ONE)

  fun contains(number: BigInteger) = number in minInclusive..<maxExclusive
}

fun main() {
  try {
    val software = LogisticsSoftware(readInput())

    println(software.apply(2026))
    println(software.countInputs(2026))
  } catch (e: Error) {
    e.printStackTrace()
  }
}