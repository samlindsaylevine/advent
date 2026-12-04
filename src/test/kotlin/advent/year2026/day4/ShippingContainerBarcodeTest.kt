package advent.year2026.day4

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class ShippingContainerBarcodeTest {

  @ParameterizedTest
  @CsvSource(
    "rgbrgbrgbr, 3",
    "?rv, 2",
    "o??v???y, 5",
    "??bg?v??, 4",
    "??b?????, 1",
    "???, 1"
  )
  fun `reference inputs -- minimumNumberOfInstructions -- reference values`(input: String, expected: Int) {
    val barcode = ShippingContainerBarcode(input)

    val result = barcode.minimumNumberOfInstructions()

    assertThat(result).isEqualTo(expected)
  }

  @Test
  fun `larger input -- minimumNumberOfInstructions -- 16`() {
    val input = "rro???g?g?????r???????g???yy?v?o???vb?g???y??v?or????r?o????????r??v?r"
    val barcode = ShippingContainerBarcode(input)

    val result = barcode.minimumNumberOfInstructions()

    assertThat(result).isEqualTo(16)
  }
}