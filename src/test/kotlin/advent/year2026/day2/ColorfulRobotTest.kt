package advent.year2026.day2

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class ColorfulRobotTest {

  @ParameterizedTest
  @CsvSource(
    "obbvb, 16",
    "roygbv, 11",
    "vbgyor, 30",
    "vvvvvv, 35",
  )
  fun `distance traveled -- reference inputs -- reference distances`(program: String, expectedDistance: Int) {
    val robot = ColorfulRobot(program)

    val distanceTraveled = robot.distanceTraveled()

    assertThat(distanceTraveled).isEqualTo(expectedDistance)
  }

  @ParameterizedTest
  @CsvSource(
    "rybryb, rrbbyy",
    "vrvbvg, rvvvbg"
  )
  fun `rearranged -- reference inputs -- expected new programs`(program: String, expectedNewProgram: String) {
    val robot = ColorfulRobot(program)

    val rearranged = robot.rearranged()
    val newProgram = rearranged.program.joinToString(separator = "")

    assertThat(newProgram).isEqualTo(expectedNewProgram)
  }

  @ParameterizedTest
  @CsvSource(
    "rybryb, 32",
    "vrvbvg, 33",
    "groovyyoyo, 55",
    "roygbvroygbvroygbv, 103",
  )
  fun `rearranged -- reference inputs -- expected new distance`(program: String, expectedDistance: Int) {
    val robot = ColorfulRobot(program)

    val distanceTraveled = robot.rearranged().distanceTraveled()

    assertThat(distanceTraveled).isEqualTo(expectedDistance)
  }
}