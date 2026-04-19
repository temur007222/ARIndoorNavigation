package com.temurx.arindoornavigation.data.local


import android.content.Context
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.temurx.arindoornavigation.data.models.*

class BuildingDataParser(private val context: Context) {

    fun loadBuildingData(resourceId: Int): BuildingGraph {
        val jsonString = context.resources.openRawResource(resourceId)
            .bufferedReader()
            .use { it.readText() }

        val buildingData = Gson().fromJson(jsonString, BuildingDataJson::class.java)
        return buildingData.toBuildingGraph()
    }

    private data class BuildingDataJson(
        @SerializedName("building_name") val buildingName: String,
        val floors: Int,
        val nodes: List<NodeJson>,
        val edges: List<EdgeJson>
    ) {
        fun toBuildingGraph(): BuildingGraph {
            val graph = BuildingGraph()

            // Add all nodes
            nodes.forEach { nodeJson ->
                val node = BuildingNode(
                    id = nodeJson.id,
                    name = nodeJson.name,
                    type = BuildingNode.NodeType.valueOf(nodeJson.type),
                    floor = nodeJson.floor,
                    position = Position3D(
                        x = nodeJson.position.x,
                        y = nodeJson.position.y,
                        z = nodeJson.position.z
                    ),
                    connectedNodes = nodeJson.connectedNodes.toMutableList()
                )
                graph.addNode(node)
            }

            // Add all edges
            edges.forEach { edge ->
                graph.addEdge(edge.from, edge.to, edge.distance)
            }

            return graph
        }
    }

    private data class NodeJson(
        val id: String,
        val name: String,
        val type: String,
        val floor: Int,
        val position: PositionJson,
        @SerializedName("connected_nodes") val connectedNodes: List<String>
    )

    private data class PositionJson(
        val x: Float,
        val y: Float,
        val z: Float
    )

    private data class EdgeJson(
        val from: String,
        val to: String,
        val distance: Float
    )
}