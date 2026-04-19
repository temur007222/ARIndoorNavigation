package com.temurx.arindoornavigation.ui.map

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.temurx.arindoornavigation.R
import com.temurx.arindoornavigation.data.local.BuildingDataParser
import com.temurx.arindoornavigation.data.models.BuildingGraph
import com.temurx.arindoornavigation.data.models.NavigationPath
import com.temurx.arindoornavigation.databinding.ActivityMapNavigationBinding
import com.temurx.arindoornavigation.domain.pathfinding.AStarAlgorithm
import com.temurx.arindoornavigation.ui.ar.ARNavigationActivity
import com.temurx.arindoornavigation.ui.testing.AlgorithmTestingActivity
import com.temurx.arindoornavigation.utils.ARCoreHelper
import com.temurx.arindoornavigation.utils.Logger
import com.temurx.arindoornavigation.utils.MathUtils

class MapNavigationActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "MapNavigation"
    }

    private lateinit var binding: ActivityMapNavigationBinding
    private lateinit var buildingGraph: BuildingGraph
    private var navigationPath: NavigationPath? = null
    private var currentViewMode = ViewMode.TOP_DOWN
    private var currentWaypointIndex = 0

    enum class ViewMode {
        TOP_DOWN,
        FIRST_PERSON
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMapNavigationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        loadBuildingData()
        computeAndDisplayPath()
        setupFloorSelector()
        setupViewSwitcher()
        setupARButton()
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
            Logger.i(TAG, "Building data loaded")
        } catch (e: Exception) {
            Logger.e(TAG, "Error loading building data", e)
            showError("Failed to load map data")
            finish()
        }
    }

    private fun computeAndDisplayPath() {
        val startNodeId = intent.getStringExtra(AlgorithmTestingActivity.EXTRA_START_NODE_ID)
        val endNodeId = intent.getStringExtra(AlgorithmTestingActivity.EXTRA_END_NODE_ID)

        if (startNodeId == null || endNodeId == null) {
            showError("Invalid route parameters")
            finish()
            return
        }

        // Compute path using A*
        val algorithm = AStarAlgorithm()
        navigationPath = algorithm.findPath(buildingGraph, startNodeId, endNodeId)

        val path = navigationPath
        if (path == null) {
            showError("Could not find route")
            finish()
            return
        }

        // Set data to map view
        binding.mapView.setNodes(buildingGraph.getAllNodes().toList())
        binding.mapView.setPath(path)

        // Display route info
        binding.tvDistance.text = String.format("%.1f m", path.totalDistance)
        binding.tvEstTime.text = "${path.estimatedTime} sec"
        binding.tvWaypoints.text = "${path.nodes.size}"

        // Populate route summary header
        binding.tvRouteStart.text = path.nodes.firstOrNull()?.name ?: "Start"
        binding.tvRouteEnd.text = path.nodes.lastOrNull()?.name ?: "Destination"

        // Set initial floor to start node's floor
        val startFloor = path.nodes.firstOrNull()?.floor ?: 1
        binding.mapView.setFloor(startFloor)

        when (startFloor) {
            1 -> binding.chipFloor1.isChecked = true
            2 -> binding.chipFloor2.isChecked = true
            3 -> binding.chipFloor3.isChecked = true
        }

        // Initialize first-person view
        updateFirstPersonView()

        Logger.i(TAG, "Path displayed: ${path.nodes.size} waypoints, ${path.totalDistance}m")
    }

    private fun setupFloorSelector() {
        binding.chipGroupFloors.setOnCheckedStateChangeListener { _, _ ->
            val selectedFloor = when {
                binding.chipFloor1.isChecked -> 1
                binding.chipFloor2.isChecked -> 2
                binding.chipFloor3.isChecked -> 3
                else -> 1
            }

            binding.mapView.setFloor(selectedFloor)
            Logger.d(TAG, "Switched to floor $selectedFloor")
        }
    }

    private fun setupViewSwitcher() {
        // Initially show top view
        showTopDownView()

        binding.btnTopView.setOnClickListener {
            showTopDownView()
        }

        binding.btnFirstPersonView.setOnClickListener {
            showFirstPersonView()
        }

        // Setup navigation controls
        setupNavigationControls()
    }

    private fun setupNavigationControls() {
        binding.btnNext.setOnClickListener {
            navigateToNextWaypoint()
        }

        binding.btnPrevious.setOnClickListener {
            navigateToPreviousWaypoint()
        }
    }

    private fun showTopDownView() {
        currentViewMode = ViewMode.TOP_DOWN

        binding.mapView.visibility = View.VISIBLE
        binding.firstPersonView.visibility = View.GONE
        binding.floorScrollView.visibility = View.VISIBLE
        binding.navigationControls.visibility = View.GONE

        binding.btnTopView.apply {
            text = "Top View"
            isEnabled = false
        }
        binding.btnFirstPersonView.apply {
            text = "First Person"
            isEnabled = true
        }

        Logger.d(TAG, "Switched to top-down view")
    }

    private fun showFirstPersonView() {
        currentViewMode = ViewMode.FIRST_PERSON

        binding.mapView.visibility = View.GONE
        binding.firstPersonView.visibility = View.VISIBLE
        binding.floorScrollView.visibility = View.GONE
        binding.navigationControls.visibility = View.VISIBLE

        binding.btnTopView.apply {
            text = "Top View"
            isEnabled = true
        }
        binding.btnFirstPersonView.apply {
            text = "First Person"
            isEnabled = false
        }

        updateFirstPersonView()
        updateNavigationControls()

        Logger.d(TAG, "Switched to first-person view")
    }

    private fun navigateToNextWaypoint() {
        val path = navigationPath ?: return

        if (currentWaypointIndex < path.nodes.size - 1) {
            currentWaypointIndex++
            updateFirstPersonView()
            updateNavigationControls()
            Logger.d(TAG, "Advanced to waypoint $currentWaypointIndex")
        } else {
            showToast("You have arrived at your destination!")
        }
    }

    private fun navigateToPreviousWaypoint() {
        if (currentWaypointIndex > 0) {
            currentWaypointIndex--
            updateFirstPersonView()
            updateNavigationControls()
            Logger.d(TAG, "Moved back to waypoint $currentWaypointIndex")
        }
    }

    private fun updateNavigationControls() {
        val path = navigationPath ?: return

        // Update step counter
        binding.tvCurrentStep.text = "Step ${currentWaypointIndex + 1}/${path.nodes.size}"

        // Enable/disable buttons
        binding.btnPrevious.isEnabled = currentWaypointIndex > 0
        binding.btnNext.isEnabled = currentWaypointIndex < path.nodes.size - 1
    }

    private fun showToast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }

    private fun setupARButton() {
        val arCoreHelper = ARCoreHelper(this)
        if (arCoreHelper.isARCoreAvailable()) {
            binding.btnSwitchToAR.visibility = View.VISIBLE
        }

        binding.btnSwitchToAR.setOnClickListener {
            val startId = intent.getStringExtra(AlgorithmTestingActivity.EXTRA_START_NODE_ID)
            val endId = intent.getStringExtra(AlgorithmTestingActivity.EXTRA_END_NODE_ID)

            val arIntent = Intent(this, ARNavigationActivity::class.java).apply {
                putExtra(ARNavigationActivity.EXTRA_START_NODE_ID, startId)
                putExtra(ARNavigationActivity.EXTRA_END_NODE_ID, endId)
                putExtra(ARNavigationActivity.EXTRA_ALGORITHM, "A*")
            }
            startActivity(arIntent)
        }
    }

    private fun updateFirstPersonView() {
        val path = navigationPath ?: return

        if (currentWaypointIndex >= path.nodes.size) {
            currentWaypointIndex = 0
        }

        val currentNode = path.nodes[currentWaypointIndex]
        val nextNode = if (currentWaypointIndex + 1 < path.nodes.size) {
            path.nodes[currentWaypointIndex + 1]
        } else null

        val instruction = if (currentWaypointIndex < path.instructions.size) {
            path.instructions[currentWaypointIndex]
        } else null

        val distance = if (nextNode != null) {
            MathUtils.distance3D(
                currentNode.position.x, currentNode.position.y, currentNode.position.z,
                nextNode.position.x, nextNode.position.y, nextNode.position.z
            )
        } else 0f

        binding.firstPersonView.setNavigationData(
            currentNode,
            nextNode,
            instruction,
            distance
        )
    }

    private fun showError(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_LONG).show()
    }
}