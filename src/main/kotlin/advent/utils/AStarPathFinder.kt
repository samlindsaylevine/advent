package advent.utils

import java.util.*


class AStarPathFinder {

  fun <Node> findShortestPath(
    start: Node,
    goal: Node,
    neighbors: (Node) -> Iterable<Node>,
    heuristic: (Node) -> Int,
  ) = findShortestPathWeightedEdges(
    start = start,
    goal = goal,
    neighbors = { node: Node -> neighbors(node).map { GraphEdge(it, 1) } },
    heuristic = heuristic
  )

  fun <Node> findShortestPathWeightedEdges(
    start: Node,
    goal: Node,
    neighbors: (Node) -> Iterable<GraphEdge<Node>>,
    heuristic: (Node) -> Int,
  ) = findShortestPathToCondition(start, { it == goal }, neighbors, heuristic)

  fun <Node> findShortestPathToCondition(
    start: Node,
    reachedGoal: (Node) -> Boolean,
    neighbors: (Node) -> Iterable<GraphEdge<Node>>,
    heuristic: (Node) -> Int,
    ensureOptimal: Boolean = true
  ): List<Node>? {
    // A priority queue of already discovered nodes, whose priority value in the queue is our current best
    // guess as to how cheap a path from start to finish, passing through that node, could be.
    val discoveredNodes = PriorityQueue(Comparator.comparingInt(NodeAndPriority<Node>::priority))

    // Scanning the priority queue to find the priority of a node inside it is O(N), so to speed that up, we'll
    // also maintain a separate set of which nodes are there to not have to do unnecessary linear scans.
    val nodesInQueue = mutableSetOf<Node>()
    discoveredNodes.add(NodeAndPriority(start, Int.MAX_VALUE))
    nodesInQueue.add(start)

    // The value for each entry is the node immediately preceding the key along the cheapest path to the key that
    // is currently known.
    val cameFrom = mutableMapOf<Node, Node>()

    // The cheapest known path from the start to a node.
    val cheapestKnownPathCost = mutableMapOf<Node, Int>()
    cheapestKnownPathCost[start] = 0
    fun cheapestKnownPathCostTo(node: Node) = cheapestKnownPathCost.getOrDefault(node, Int.MAX_VALUE)

    while (discoveredNodes.isNotEmpty()) {
      val (current, _) = discoveredNodes.remove()
      nodesInQueue.remove(current)
      if (reachedGoal(current)) {
        // Found the goal; reconstitute the path and return it.
        val output = mutableListOf<Node>()
        var currentNodeOnPath: Node? = current
        while (currentNodeOnPath != null) {
          output.add(currentNodeOnPath)
          currentNodeOnPath = cameFrom[currentNodeOnPath]
        }
        output.reverse()
        return output
      }

      neighbors(current).forEach { edge ->
        val (neighbor, edgeCost) = edge
        val newCostToNeighbor = cheapestKnownPathCostTo(current) + edgeCost
        if (newCostToNeighbor < cheapestKnownPathCostTo(neighbor)) {
          // Found a new node, or a new and better path to this node.
          cameFrom[neighbor] = current
          cheapestKnownPathCost[neighbor] = newCostToNeighbor

          if (neighbor in nodesInQueue && ensureOptimal) {
            discoveredNodes.removeIf { it.node == neighbor }
          }

          if (ensureOptimal || neighbor !in nodesInQueue) {
            discoveredNodes.add(NodeAndPriority(neighbor, newCostToNeighbor + heuristic(neighbor)))
            nodesInQueue.add(neighbor)
          }
        }
      }
    }

    // We exhausted all reachable nodes and could not reach the goal.
    return null
  }

  private data class NodeAndPriority<Node>(val node: Node, val priority: Int)
}

// A representation of a one-way edge in a graph, including the destination node Neighbor and the cost of the edge.
data class GraphEdge<Node>(val neighbor: Node, val cost: Int)