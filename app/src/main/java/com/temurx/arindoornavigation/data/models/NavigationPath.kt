package com.temurx.arindoornavigation.data.models

data class NavigationPath(
    val nodes: List<BuildingNode>,
    val totalDistance: Float,
    val estimatedTime: Int, // seconds
    val instructions: List<NavigationInstruction>
)

data class NavigationInstruction(
    val type: InstructionType,
    val description: String,
    val atNode: BuildingNode,
    val distance: Float? = null
) {
    enum class InstructionType {
        START,
        STRAIGHT,
        TURN_LEFT,
        TURN_RIGHT,
        GO_UPSTAIRS,
        GO_DOWNSTAIRS,
        TAKE_ELEVATOR,
        DESTINATION
    }
}