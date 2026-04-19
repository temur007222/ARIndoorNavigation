package com.temurx.arindoornavigation.domain.pathfinding

import com.temurx.arindoornavigation.data.models.BuildingGraph
import com.temurx.arindoornavigation.data.models.NavigationPath

interface PathfindingAlgorithm {
    fun findPath(
        graph: BuildingGraph,
        startNodeId: String,
        endNodeId: String
    ): NavigationPath?

    fun getAlgorithmName(): String
    fun getNodesExplored(): Int
    fun getComputationTimeMs(): Long
}