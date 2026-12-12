package advent.year2026.day11

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class LogisticsSoftwareTest {

  @Test
  fun `apply -- sample program, input 2026 -- 3545`() {
    val input = """
acc = acc + 48 if acc < 460
acc = 1538 - acc
acc = 2109 - acc if acc > 1055
acc = acc + 513
acc = acc + -8 if acc > 1554
acc = 3937 - acc
acc = 4773 - acc if acc > 2385
acc = acc + 1 if acc > 2380
acc = 4765 - acc if acc < 2382
acc = acc + -1 if acc < 2384
acc = 4769 - acc if acc < 2385
acc = acc + -359
    """.trimIndent()
    val software = LogisticsSoftware(input)

    val result = software.apply(2026)

    assertThat(result).isEqualTo(3545)
  }

  @Test
  fun `countInputs -- sample program, 2026 -- 40`() {
    val input = """
acc = acc + 48 if acc < 460
acc = 1538 - acc
acc = 2109 - acc if acc > 1055
acc = acc + 513
acc = acc + -8 if acc > 1554
acc = 3937 - acc
acc = 4773 - acc if acc > 2385
acc = acc + 1 if acc > 2380
acc = 4765 - acc if acc < 2382
acc = acc + -1 if acc < 2384
acc = 4769 - acc if acc < 2385
acc = acc + -359
    """.trimIndent()
    val software = LogisticsSoftware(input)

    val count = software.countInputs(output = 2026)

    assertThat(count).isEqualTo(40)
  }
}