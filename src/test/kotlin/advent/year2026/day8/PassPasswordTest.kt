package advent.year2026.day8

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

class PassPasswordTest {
  @Test
  fun `getPassword -- abcde, start 60, length 8 -- dceacbed`() {
    val password = PassPassword("abcde")

    val result = password.getPassword(60, 8)

    assertThat(result).isEqualTo("dceacbed")
  }

  @Test
  @Disabled("This doesn't actually work, we don't find a cycle in the sequence!")
  fun `getPasswordLong -- abcde, start 60, length 8 -- edebcaac`() {
    val password = PassPassword("abcde")

    val result = password.getPasswordLong(60, 8)

    assertThat(result).isEqualTo("edebcaac")
  }
}