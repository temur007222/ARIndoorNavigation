package com.temurx.arindoornavigation.data.models

class BuildingGraph {
    private val nodes = mutableMapOf<String, BuildingNode>()
    private val edges = mutableMapOf<String, MutableMap<String, Float>>() // nodeId -> (neighborId -> distance)

    fun addNode(node: BuildingNode) {
        nodes[node.id] = node
        edges[node.id] = mutableMapOf()
    }

    fun addEdge(fromId: String, toId: String, distance: Float) {
        edges[fromId]?.set(toId, distance)
        edges[toId]?.set(fromId, distance) // Bidirectional
    }

    fun getNode(id: String): BuildingNode? = nodes[id]

    fun getNeighbors(nodeId: String): Map<String, Float> = edges[nodeId] ?: emptyMap()

    fun getAllNodes(): Collection<BuildingNode> = nodes.values

    fun getNodesByFloor(floor: Int): List<BuildingNode> =
        nodes.values.filter { it.floor == floor }
}