package com.temurx.arindoornavigation.data.models

enum class NavigationMode {
    AR_MODE,        // Full AR with camera and positioning
    MAP_MODE,       // 2D map view with manual positioning
    SIMULATION_MODE // For testing without AR hardware
}