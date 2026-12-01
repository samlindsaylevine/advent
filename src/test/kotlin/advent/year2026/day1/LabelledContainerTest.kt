package advent.year2026.day1

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class LabelledContainerTest {
  @Test
  fun `productOfThreeMostCommon -- reference input -- 186276`() {
    val input = """
      57
      57
      55
      57
      76
      78
      57
      45
      43
      78
      43
      76
      43
      78
      57
      45
      57
      76
      43
      43
      76
    """.trimIndent()
    val containers = LabelledContainer.parseStringList(input)

    val product = containers.productOfThreeMostCommon()

    assertThat(product).isEqualTo(186276)
  }

  @Test
  fun `productOfThreeLeastCommon -- reference input -- 193050`() {
    val input = """
      57
      57
      55
      57
      76
      78
      57
      45
      43
      78
      43
      76
      43
      78
      57
      45
      57
      76
      43
      43
      76
    """.trimIndent()
    val containers = LabelledContainer.parseStringList(input)

    val product = containers.productOfThreeLeastCommon()

    assertThat(product).isEqualTo(193050)
  }
}