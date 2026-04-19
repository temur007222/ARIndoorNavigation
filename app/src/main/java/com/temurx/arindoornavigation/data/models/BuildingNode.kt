package com.temurx.arindoornavigation.data.models

data class BuildingNode(
    val id: String,
    val name: String,
    val type: NodeType,
    val floor: Int,
    val position: Position3D,
    val connectedNodes: MutableList<String> = mutableListOf()
) {
    enum class NodeType {
        ROOM,           // Classroom, office
        HALLWAY,        // Corridor waypoint
        STAIRS,         // Staircase
        ELEVATOR,       // Elevator
        ENTRANCE,       // Building entrance
        RESTROOM,       // Bathroom
        FACILITY        // Cafeteria, library, etc.
    }
}

data class Position3D(
    val x: Float,  // Meters from reference point
    val y: Float,  // Height (floor level)
    val z: Float   // Meters from reference point
)