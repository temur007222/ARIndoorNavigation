package com.temurx.arindoornavigation.ui.destination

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
import com.temurx.arindoornavigation.databinding.ActivityDestinationSelectionBinding
import com.temurx.arindoornavigation.ui.ar.ARNavigationActivity
import com.temurx.arindoornavigation.ui.start.StartSelectionActivity
import com.temurx.arindoornavigation.ui.testing.AlgorithmTestingActivity
import com.temurx.arindoornavigation.utils.Logger

class DestinationSelectionActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "DestinationSelection"
    }

    private lateinit var binding: ActivityDestinationSelectionBinding
    private lateinit var adapter: DestinationAdapter
    private lateinit var buildingGraph: BuildingGraph

    private var allDestinations = listOf<BuildingNode>()
    private var filteredDestinations = listOf<BuildingNode>()
    private var selectedFloor: Int? = null
    private var navigationMode: NavigationMode = NavigationMode.MAP_MODE
    private var startNodeId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDestinationSelectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Get intent extras
        navigationMode = intent.getStringExtra(MainActivity.EXTRA_NAVIGATION_MODE)
            ?.let { NavigationMode.valueOf(it) }
            ?: NavigationMode.MAP_MODE

        startNodeId = intent.getStringExtra(StartSelectionActivity.EXTRA_START_NODE_ID)

        setupToolbar()
        loadBuildingData()
        setupRecyclerView()
        setupSearch()
        setupFloorFilter()

        // Show start location in toolbar if available
        updateToolbarWithStartLocation()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun updateToolbarWithStartLocation() {
        startNodeId?.let { nodeId ->
            val startNode = buildingGraph.getNode(nodeId)
            startNode?.let {
                binding.toolbar.subtitle = "From: ${it.name}"
            }
        }
    }

    private fun loadBuildingData() {
        try {
            val parser = BuildingDataParser(this)
            buildingGraph = parser.loadBuildingData(R.raw.building_data)

            // Get all rooms and facilities (exclude hallways and stairs)
            allDestinations = buildingGraph.getAllNodes()
                .filter {
                    it.type == BuildingNode.NodeType.ROOM ||
                            it.type == BuildingNode.NodeType.FACILITY ||
                            it.type == BuildingNode.NodeType.RESTROOM
                }
                .sortedBy { it.name }

            filteredDestinations = allDestinations
            Logger.i(TAG, "Loaded ${allDestinations.size} destinations")

        } catch (e: Exception) {
            Logger.e(TAG, "Error loading building data", e)
            showError("Failed to load building data")
        }
    }

    private fun setupRecyclerView() {
        adapter = DestinationAdapter { destination ->
            onDestinationSelected(destination)
        }

        binding.rvDestinations.layoutManager = LinearLayoutManager(this)
        binding.rvDestinations.adapter = adapter

        updateDestinationList()
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                filterDestinations(s?.toString() ?: "")
            }
        })
    }

    private fun setupFloorFilter() {
        binding.chipGroupFloors.setOnCheckedStateChangeListener { _, _ ->
            selectedFloor = when {
                binding.chipFloor1.isChecked -> 1
                binding.chipFloor2.isChecked -> 2
                binding.chipFloor3.isChecked -> 3
                else -> null // All floors
            }

            filterDestinations(binding.etSearch.text?.toString() ?: "")
        }
    }

    private fun filterDestinations(searchQuery: String) {
        filteredDestinations = allDestinations.filter { destination ->
            // Filter by floor
            val floorMatches = selectedFloor == null || destination.floor == selectedFloor

            // Filter by search query
            val searchMatches = searchQuery.isEmpty() ||
                    destination.name.contains(searchQuery, ignoreCase = true) ||
                    destination.type.name.contains(searchQuery, ignoreCase = true)

            floorMatches && searchMatches
        }

        updateDestinationList()
    }

    private fun updateDestinationList() {
        adapter.submitList(filteredDestinations)

        // Show/hide empty state
        if (filteredDestinations.isEmpty()) {
            binding.rvDestinations.visibility = View.GONE
            binding.llEmptyState.visibility = View.VISIBLE
        } else {
            binding.rvDestinations.visibility = View.VISIBLE
            binding.llEmptyState.visibility = View.GONE
        }

        Logger.d(TAG, "Showing ${filteredDestinations.size} destinations")
    }

    private fun onDestinationSelected(destination: BuildingNode) {
        Logger.i(TAG, "Selected destination: ${destination.name}")

        // Get start node (or use default)
        val startNode = startNodeId?.let { buildingGraph.getNode(it) }
            ?: buildingGraph.getAllNodes().firstOrNull { it.type == BuildingNode.NodeType.ENTRANCE }

        if (startNode == null) {
            showError("Start location not found")
            return
        }

        if (navigationMode == NavigationMode.AR_MODE) {
            // AR mode: go directly to camera-based AR navigation
            val intent = Intent(this, ARNavigationActivity::class.java).apply {
                putExtra(ARNavigationActivity.EXTRA_START_NODE_ID, startNode.id)
                putExtra(ARNavigationActivity.EXTRA_END_NODE_ID, destination.id)
                putExtra(ARNavigationActivity.EXTRA_ALGORITHM, "A*")
            }
            startActivity(intent)
        } else {
            // Other modes: go through algorithm testing first
            val intent = Intent(this, AlgorithmTestingActivity::class.java).apply {
                putExtra(MainActivity.EXTRA_NAVIGATION_MODE, navigationMode.name)
                putExtra(AlgorithmTestingActivity.EXTRA_START_NODE_ID, startNode.id)
                putExtra(AlgorithmTestingActivity.EXTRA_END_NODE_ID, destination.id)
            }
            startActivity(intent)
        }
    }

    private fun showToast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }

    private fun showError(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_LONG).show()
    }
}