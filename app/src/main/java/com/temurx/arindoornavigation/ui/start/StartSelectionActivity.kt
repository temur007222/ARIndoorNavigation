package com.temurx.arindoornavigation.ui.start

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.temurx.arindoornavigation.MainActivity
import com.temurx.arindoornavigation.R
import com.temurx.arindoornavigation.data.local.BuildingDataParser
import com.temurx.arindoornavigation.data.models.BuildingGraph
import com.temurx.arindoornavigation.data.models.BuildingNode
import com.temurx.arindoornavigation.data.models.NavigationMode
import com.temurx.arindoornavigation.databinding.ActivityStartSelectionBinding
import com.temurx.arindoornavigation.ui.destination.DestinationAdapter
import com.temurx.arindoornavigation.ui.destination.DestinationSelectionActivity
import com.temurx.arindoornavigation.utils.Logger

class StartSelectionActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "StartSelection"
        const val EXTRA_START_NODE_ID = "start_node_id"
    }

    private lateinit var binding: ActivityStartSelectionBinding
    private lateinit var adapter: DestinationAdapter
    private lateinit var buildingGraph: BuildingGraph

    private var allLocations = listOf<BuildingNode>()
    private var filteredLocations = listOf<BuildingNode>()
    private var selectedFloor: Int? = null
    private var navigationMode: NavigationMode = NavigationMode.MAP_MODE
    private var defaultStartNode: BuildingNode? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStartSelectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Get navigation mode from intent
        navigationMode = intent.getStringExtra(MainActivity.EXTRA_NAVIGATION_MODE)
            ?.let { NavigationMode.valueOf(it) }
            ?: NavigationMode.MAP_MODE

        setupToolbar()
        loadBuildingData()
        setupRecyclerView()
        setupSearch()
        setupFloorFilter()
        setupDefaultButton()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun loadBuildingData() {
        try {
            val parser = BuildingDataParser(this)
            buildingGraph = parser.loadBuildingData(R.raw.building_data)

            // Find default start point (Main Entrance)
            defaultStartNode = buildingGraph.getAllNodes()
                .firstOrNull { it.type == BuildingNode.NodeType.ENTRANCE }

            // Get all accessible locations (exclude hallways)
            allLocations = buildingGraph.getAllNodes()
                .filter {
                    it.type == BuildingNode.NodeType.ROOM ||
                            it.type == BuildingNode.NodeType.FACILITY ||
                            it.type == BuildingNode.NodeType.RESTROOM ||
                            it.type == BuildingNode.NodeType.ENTRANCE
                }
                .sortedBy { it.name }

            filteredLocations = allLocations
            Logger.i(TAG, "Loaded ${allLocations.size} start locations")

        } catch (e: Exception) {
            Logger.e(TAG, "Error loading building data", e)
            showError("Failed to load building data")
        }
    }

    private fun setupDefaultButton() {
        binding.btnUseCurrentLocation.setOnClickListener {
            val startNode = defaultStartNode
            if (startNode != null) {
                onStartLocationSelected(startNode)
            } else {
                showError("Default start location not available")
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = DestinationAdapter { location ->
            onStartLocationSelected(location)
        }

        binding.rvLocations.layoutManager = LinearLayoutManager(this)
        binding.rvLocations.adapter = adapter

        updateLocationList()
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                filterLocations(s?.toString() ?: "")
            }
        })
    }

    private fun setupFloorFilter() {
        binding.chipGroupFloors.setOnCheckedStateChangeListener { _, _ ->
            selectedFloor = when {
                binding.chipFloor1.isChecked -> 1
                binding.chipFloor2.isChecked -> 2
                binding.chipFloor3.isChecked -> 3
                else -> null
            }

            filterLocations(binding.etSearch.text?.toString() ?: "")
        }
    }

    private fun filterLocations(searchQuery: String) {
        filteredLocations = allLocations.filter { location ->
            val floorMatches = selectedFloor == null || location.floor == selectedFloor
            val searchMatches = searchQuery.isEmpty() ||
                    location.name.contains(searchQuery, ignoreCase = true) ||
                    location.type.name.contains(searchQuery, ignoreCase = true)

            floorMatches && searchMatches
        }

        updateLocationList()
    }

    private fun updateLocationList() {
        adapter.submitList(filteredLocations)

        if (filteredLocations.isEmpty()) {
            binding.rvLocations.visibility = View.GONE
            binding.llEmptyState.visibility = View.VISIBLE
        } else {
            binding.rvLocations.visibility = View.VISIBLE
            binding.llEmptyState.visibility = View.GONE
        }

        Logger.d(TAG, "Showing ${filteredLocations.size} locations")
    }

    private fun onStartLocationSelected(startNode: BuildingNode) {
        Logger.i(TAG, "Selected start location: ${startNode.name}")

        // Go to destination selection with start node
        val intent = Intent(this, DestinationSelectionActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_NAVIGATION_MODE, navigationMode.name)
            putExtra(EXTRA_START_NODE_ID, startNode.id)
        }
        startActivity(intent)
        finish()
    }

    private fun showError(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_LONG).show()
    }
}