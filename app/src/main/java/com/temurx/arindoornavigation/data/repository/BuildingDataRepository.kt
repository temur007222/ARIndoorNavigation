package com.temurx.arindoornavigation.data.repository

import android.content.Context
import com.temurx.arindoornavigation.R
import com.temurx.arindoornavigation.data.local.BuildingDataParser
import com.temurx.arindoornavigation.data.models.BuildingGraph

class BuildingDataRepository(private val context: Context) {

    private var cachedGraph: BuildingGraph? = null

    fun getBuildingGraph(): BuildingGraph {
        if (cachedGraph == null) {
            val parser = BuildingDataParser(context)
            cachedGraph = parser.loadBuildingData(R.raw.building_data)
        }
        return cachedGraph!!
    }

    fun refreshData() {
        cachedGraph = null
    }
}