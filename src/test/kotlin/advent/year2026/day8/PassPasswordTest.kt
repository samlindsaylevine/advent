package advent.year2026.day8

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class PassPasswordTest {
  @Test
  fun `getPassword -- abcde, start 60, length 8 -- dceacbed`() {
    val password = PassPassword("abcde")

    val result = password.getPassword(60, 8)

    assertThat(result).isEqualTo("dceacbed")
  }

  @Test
  fun `getPasswordLong -- abcde, start 60, length 8 -- edebcaac`() {
    val password = PassPassword("abcde")

    val result = password.getPassword(100000000000000L + 60, 8)

    assertThat(result).isEqualTo("edebcaac")
  }

  @ParameterizedTest
  @CsvSource(
    "0, 0, 0",
    "1, 1, 0",
    "2, 1, 1",
    "3, 2, 0",
    "4, 2, 1",
    "5, 2, 2",
    "6, 3, 0",
    "7, 3, 1",
    "8, 3, 2",
    "9, 3, 3",
    "10, 4, 0",
    "11, 4, 1",
    "12, 4, 2",
    "13, 4, 3",
    "14, 4, 4"
  )
  fun `triangleNumber -- first few rows -- match up`(number: Long, expectedRow: Long, expectedIndex: Long) {
    val result = triangleNumber(number)

    assertThat(result).isEqualTo(expectedRow to expectedIndex)
  }
}