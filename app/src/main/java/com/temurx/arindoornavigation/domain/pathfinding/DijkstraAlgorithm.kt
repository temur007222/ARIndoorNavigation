package com.temurx.arindoornavigation.domain.pathfinding

import com.temurx.arindoornavigation.data.models.*
import java.util.*

class DijkstraAlgorithm : PathfindingAlgorithm {
    private var nodesExplored = 0
    private var computationTime = 0L

    override fun findPath(
        graph: BuildingGraph,
        startNodeId: String,
        endNodeId: String
    ): NavigationPath? {
        val startTime = System.currentTimeMillis()
        nodesExplored = 0

        val distances = mutableMapOf<String, Float>()
        val previous = mutableMapOf<String, String>()
        val priorityQueue = PriorityQueue<NodeDistance>(compareBy { it.distance })

        // Initialize
        graph.getAllNodes().forEach { node ->
            distances[node.id] = Float.MAX_VALUE
        }
        distances[startNodeId] = 0f
        priorityQueue.add(NodeDistance(startNodeId, 0f))

        while (priorityQueue.isNotEmpty()) {
            val current = priorityQueue.poll()
            nodesExplored++

            if (current.nodeId == endNodeId) {
                computationTime = System.currentTimeMillis() - startTime
                return reconstructPath(graph, previous, endNodeId)
            }

            if (current.distance > distances[current.nodeId]!!) continue

            val neighbors = graph.getNeighbors(current.nodeId)
            for ((neighborId, edgeWeight) in neighbors) {
                val newDistance = distances[current.nodeId]!! + edgeWeight

                if (newDistance < distances[neighborId]!!) {
                    distances[neighborId] = newDistance
                    previous[neighborId] = current.nodeId
                    priorityQueue.add(NodeDistance(neighborId, newDistance))
                }
            }
        }

        computationTime = System.currentTimeMillis() - startTime
        return null
    }

    private fun reconstructPath(
        graph: BuildingGraph,
        previous: Map<String, String>,
        endNodeId: String
    ): NavigationPath {
        // Similar to A* reconstruction - reuse the same logic
        val astar = AStarAlgorithm()
        // Call the same reconstruction method
        // For simplicity, I'll implement inline:

        val path = mutableListOf<BuildingNode>()
        var current = endNodeId

        while (previous.containsKey(current)) {
            path.add(0, graph.getNode(current)!!)
            current = previous[current]!!
        }
        path.add(0, graph.getNode(current)!!)

        // Calculate distance and generate instructions (same as A*)
        var totalDistance = 0f
        for (i in 0 until path.size - 1) {
            val neighbors = graph.getNeighbors(path[i].id)
            totalDistance += neighbors[path[i + 1].id] ?: 0f
        }

        return NavigationPath(
            nodes = path,
            totalDistance = totalDistance,
            estimatedTime = (totalDistance / 1.4f).toInt(),
            instructions = emptyList() // Simplified for comparison
        )
    }

    override fun getAlgorithmName() = "Dijkstra's Algorithm"
    override fun getNodesExplored() = nodesExplored
    override fun getComputationTimeMs() = computationTime

    private data class NodeDistance(val nodeId: String, val distance: Float)
}