package advent.year2026.day9

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class MainboardTest {

  @Test
  fun `printing time -- tiny mainboard -- 50104`() {
    val input = """
F-7
|#|
L-J      
    """.trimIndent()
    val mainboard = Mainboard.parse(input)

    val printingTime = mainboard.printingTime()

    assertThat(printingTime).isEqualTo(50104)
  }

  @Test
  fun `printing time -- medium mainboard -- 290521`() {
    val input = """
F-7#F7
L.....
F..JF.
L..7..
F.....
L-J#LJ   
    """.trimIndent()
    val mainboard = Mainboard.parse(input)

    val printingTime = mainboard.printingTime()

    assertThat(printingTime).isEqualTo(290521)
  }

  @Test
  fun `printing time -- large mainboard -- 1853455`() {
    val input = """
F7F-.....7
|||F..|L..
..||FJL-..
...LJF-..J
L..7#L..-7
F..JF-.F7|
|F7#L..|||
|||F...JLJ
||||..---7
LJLJL----J
    """.trimIndent()
    val mainboard = Mainboard.parse(input)

    val printingTime = mainboard.printingTime()

    assertThat(printingTime).isEqualTo(1853455)
  }

  @Test
  fun `deduced -- first example -- first result`() {
    val input = """
...#..
......
F...F.
L..7..
......
...#..
    """.trimIndent()
    val mainboard = Mainboard.parse(input)

    val deduced = mainboard.deduced()

    val expected = """
F-7#F7
L.....
F..JF.
L..7..
F.....
L-J#LJ   
    """.trimIndent().trim()
    assertThat(deduced.toString()).isEqualTo(expected)
  }

  @Test
  fun `deduced -- larger example -- expected result`() {
    val input = """
..........
.|.F..|...
..|....-..
...L.F-..J
L...#...-.
.....-...|
..7#L..|..
|.........
..||..-.-.
..........
    """.trimIndent()
    val mainboard = Mainboard.parse(input)

    val deduced = mainboard.deduced()

    val expected = """
F7F-.....7
|||F..|L..
..||FJL-..
...LJF-..J
L..7#L..-7
F..JF-.F7|
|F7#L..|||
|||F...JLJ
||||..---7
LJLJL----J 
    """.trimIndent().trim()
    assertThat(deduced.toString()).isEqualTo(expected)
  }
}