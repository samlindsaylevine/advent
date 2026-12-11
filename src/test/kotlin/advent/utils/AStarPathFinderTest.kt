package advent.utils

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import kotlin.math.abs

class AStarPathFinderTest {

  @Test
  fun `find -- double or subtract 1 -- finds expected path`() {
    fun next(current: Int) = listOf(2 * current, current - 1)

    val path = AStarPathFinder().findShortestPath(1, 100, ::next, { 0 })

    assertThat(path).containsExactly(1, 2, 4, 8, 7, 14, 13, 26, 25, 50, 100)
  }

  @Test
  fun `find -- walk on grid, avoid origin -- finds expected path`() {
    val start = Point(-1, -1)
    val goal = Point(1, 1)

    fun next(current: Point) = current.adjacentNeighbors.filter { it != Point(0, 0) }

    val path = AStarPathFinder().findShortestPath(start, goal, ::next) { it.distanceFrom(goal) }

    assertThat(path).containsExactly(
      Point(-1, -1),
      Point(-1, 0),
      Point(-1, 1),
      Point(0, 1),
      Point(1, 1)
    )
  }

  @Test
  fun `find -- no legal paths -- returns null`() {
    fun next(current: Int) = listOf(current - 1, current + 1)
      .filter { it in 0..3 }

    val path = AStarPathFinder().findShortestPath(0, 5, ::next) { abs(5 - it) }

    assertThat(path).isNull()
  }

  @Test
  fun `find -- cheapest path is not the shortest -- returns cheapest`() {
    fun next(current: Char) = when (current) {
      'A' -> listOf(GraphEdge('B', 1), GraphEdge('D', 2), GraphEdge('G', 12))
      'B' -> listOf(GraphEdge('C', 1))
      'C' -> listOf(GraphEdge('D', 1))
      'D' -> listOf(GraphEdge('E', 1), GraphEdge('G', 2))
      'E' -> listOf(GraphEdge('F', 1))
      'F' -> listOf(GraphEdge('G', 1))
      else -> emptyList()
    }

    val path = AStarPathFinder().findShortestPathWeightedEdges('A', 'G', ::next) { 0 }

    assertThat(path).containsExactly('A', 'D', 'G')
  }

  @Test
  fun `find -- start is already at goal -- path has one entry`() {
    val path = AStarPathFinder().findShortestPath(1, 1, { emptyList() }, { 0 })

    assertThat(path).containsExactly(1)
  }

  @Test
  fun `find -- boolean test - finds nearest`() {
    val start = Point(0, 0)
    fun test(node: Point) = node.x > 2 && node.y > 2
    fun next(current: Point) = current.eightNeighbors
      .map { GraphEdge(it, 1) }

    val path = AStarPathFinder().findShortestPathToCondition(start, ::test, ::next, heuristic = { -(it.x + it.y) })

    assertThat(path).containsExactly(
      Point(0, 0),
      Point(1, 1),
      Point(2, 2),
      Point(3, 3)
    )
  }
}