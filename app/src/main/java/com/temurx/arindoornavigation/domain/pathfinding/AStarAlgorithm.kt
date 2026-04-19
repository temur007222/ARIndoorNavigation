package com.temurx.arindoornavigation.domain.pathfinding

import com.temurx.arindoornavigation.data.models.*
import java.util.*
import kotlin.math.sqrt

class AStarAlgorithm : PathfindingAlgorithm {
    private var nodesExplored = 0
    private var computationTime = 0L

    override fun findPath(
        graph: BuildingGraph,
        startNodeId: String,
        endNodeId: String
    ): NavigationPath? {
        val startTime = System.currentTimeMillis()
        nodesExplored = 0

        val startNode = graph.getNode(startNodeId) ?: return null
        val endNode = graph.getNode(endNodeId) ?: return null

        // Priority queue ordered by f-score (g + h)
        val openSet = PriorityQueue<NodeScore>(compareBy { it.fScore })
        val cameFrom = mutableMapOf<String, String>()
        val gScore = mutableMapOf<String, Float>()
        val fScore = mutableMapOf<String, Float>()

        gScore[startNodeId] = 0f
        fScore[startNodeId] = heuristic(startNode, endNode)
        openSet.add(NodeScore(startNodeId, fScore[startNodeId]!!))

        while (openSet.isNotEmpty()) {
            val current = openSet.poll()
            nodesExplored++

            if (current.nodeId == endNodeId) {
                computationTime = System.currentTimeMillis() - startTime
                return reconstructPath(graph, cameFrom, current.nodeId)
            }

            val neighbors = graph.getNeighbors(current.nodeId)
            for ((neighborId, edgeWeight) in neighbors) {
                val tentativeGScore = gScore[current.nodeId]!! + edgeWeight

                if (tentativeGScore < gScore.getOrDefault(neighborId, Float.MAX_VALUE)) {
                    cameFrom[neighborId] = current.nodeId
                    gScore[neighborId] = tentativeGScore

                    val neighbor = graph.getNode(neighborId)!!
                    fScore[neighborId] = tentativeGScore + heuristic(neighbor, endNode)

                    openSet.add(NodeScore(neighborId, fScore[neighborId]!!))
                }
            }
        }

        computationTime = System.currentTimeMillis() - startTime
        return null // No path found
    }

    private fun heuristic(from: BuildingNode, to: BuildingNode): Float {
        val dx = from.position.x - to.position.x
        val dy = (from.position.y - to.position.y) * 3 // Weight vertical movement more
        val dz = from.position.z - to.position.z
        return sqrt(dx * dx + dy * dy + dz * dz)
    }

    private fun reconstructPath(
        graph: BuildingGraph,
        cameFrom: Map<String, String>,
        endNodeId: String
    ): NavigationPath {
        val path = mutableListOf<BuildingNode>()
        var current = endNodeId

        while (cameFrom.containsKey(current)) {
            path.add(0, graph.getNode(current)!!)
            current = cameFrom[current]!!
        }
        path.add(0, graph.getNode(current)!!) // Add start node

        val totalDistance = calculateTotalDistance(graph, path)
        val instructions = generateInstructions(path)

        return NavigationPath(
            nodes = path,
            totalDistance = totalDistance,
            estimatedTime = (totalDistance / 1.4f).toInt(), // 1.4 m/s walking speed
            instructions = instructions
        )
    }

    private fun calculateTotalDistance(graph: BuildingGraph, path: List<BuildingNode>): Float {
        var distance = 0f
        for (i in 0 until path.size - 1) {
            val neighbors = graph.getNeighbors(path[i].id)
            distance += neighbors[path[i + 1].id] ?: 0f
        }
        return distance
    }

    private fun generateInstructions(path: List<BuildingNode>): List<NavigationInstruction> {
        val instructions = mutableListOf<NavigationInstruction>()

        instructions.add(
            NavigationInstruction(
                type = NavigationInstruction.InstructionType.START,
                description = "Start at ${path.first().name}",
                atNode = path.first()
            )
        )

        for (i in 1 until path.size - 1) {
            val prev = path[i - 1]
            val current = path[i]
            val next = path[i + 1]

            when {
                current.floor != prev.floor -> {
                    val type = if (current.floor > prev.floor)
                        NavigationInstruction.InstructionType.GO_UPSTAIRS
                    else
                        NavigationInstruction.InstructionType.GO_DOWNSTAIRS

                    instructions.add(
                        NavigationInstruction(
                            type = type,
                            description = "${if (current.floor > prev.floor) "Go up" else "Go down"} to floor ${current.floor}",
                            atNode = current
                        )
                    )
                }
                else -> {
                    val angle = calculateTurnAngle(prev.position, current.position, next.position)
                    val type = when {
                        angle > 45 -> NavigationInstruction.InstructionType.TURN_RIGHT
                        angle < -45 -> NavigationInstruction.InstructionType.TURN_LEFT
                        else -> NavigationInstruction.InstructionType.STRAIGHT
                    }

                    instructions.add(
                        NavigationInstruction(
                            type = type,
                            description = "Continue ${type.name.lowercase().replace('_', ' ')}",
                            atNode = current
                        )
                    )
                }
            }
        }

        instructions.add(
            NavigationInstruction(
                type = NavigationInstruction.InstructionType.DESTINATION,
                description = "Arrive at ${path.last().name}",
                atNode = path.last()
            )
        )

        return instructions
    }

    private fun calculateTurnAngle(prev: Position3D, current: Position3D, next: Position3D): Float {
        val v1x = current.x - prev.x
        val v1z = current.z - prev.z
        val v2x = next.x - current.x
        val v2z = next.z - current.z

        val angle1 = Math.atan2(v1z.toDouble(), v1x.toDouble())
        val angle2 = Math.atan2(v2z.toDouble(), v2x.toDouble())

        return Math.toDegrees(angle2 - angle1).toFloat()
    }

    override fun getAlgorithmName() = "A* Algorithm"
    override fun getNodesExplored() = nodesExplored
    override fun getComputationTimeMs() = computationTime

    private data class NodeScore(val nodeId: String, val fScore: Float)
}