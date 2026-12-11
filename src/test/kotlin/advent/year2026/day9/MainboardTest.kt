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

  @Test
  fun `deduce -- two by four -- fills in corners`() {
    val input = """
....
....
    """.trimIndent()
    val mainboard = Mainboard.parse(input)

    val deduced = mainboard.deduced()

    val expected = """
F..7
L..J
    """.trimIndent()

    assertThat(deduced.toString()).isEqualTo(expected)
  }

  @Test
  fun `withSingleLoop -- two by four -- fills in board`() {
    val input = """
....
....
    """.trimIndent()
    val mainboard = Mainboard.parse(input)

    val deduced = mainboard.deduced(singleLoop = true)

    val expected = """
F--7
L--J
    """.trimIndent()

    assertThat(deduced.toString()).isEqualTo(expected)
  }

  @Test
  fun `withSingleClosedLoop -- first example -- first result`() {
    val input = """
...#..
......
F...F.
L..7..
......
...#..
    """.trimIndent()
    val mainboard = Mainboard.parse(input)

    val withLoop = mainboard.deduced(singleLoop = true)

    val expected = """
F-7#F7
L7|FJ|
FJLJFJ
L7F7L7
FJ|L7|
L-J#LJ
    """.trimIndent().trim()
    assertThat(withLoop.toString()).isEqualTo(expected)
  }

  @Test
  fun `withSingleClosedLoop -- larger example -- expected result`() {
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

    val withLoop = mainboard.deduced(singleLoop = true)

    val expected = """
F7F-7F7F-7
|||FJ||L7|
||||FJL-J|
|LJLJF---J
L--7#L---7
F--JF-7F7|
|F7#L7||||
|||F7|LJLJ
|||||L---7
LJLJL----J
    """.trimIndent().trim()
    assertThat(withLoop.toString()).isEqualTo(expected)
  }
}