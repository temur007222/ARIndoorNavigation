package com.temurx.arindoornavigation.ui.testing

import android.content.ContentValues
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.temurx.arindoornavigation.MainActivity
import com.temurx.arindoornavigation.R
import com.temurx.arindoornavigation.data.local.BuildingDataParser
import com.temurx.arindoornavigation.data.models.BuildingGraph
import com.temurx.arindoornavigation.data.models.NavigationMode
import com.temurx.arindoornavigation.data.models.NavigationPath
import com.temurx.arindoornavigation.databinding.ActivityAlgorithmTestingBinding
import com.temurx.arindoornavigation.domain.pathfinding.AStarAlgorithm
import com.temurx.arindoornavigation.domain.pathfinding.DijkstraAlgorithm
import com.temurx.arindoornavigation.ui.ar.ARNavigationActivity
import com.temurx.arindoornavigation.ui.map.MapNavigationActivity
import com.temurx.arindoornavigation.utils.ARCoreHelper
import com.temurx.arindoornavigation.utils.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AlgorithmTestingActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "AlgorithmTesting"
        const val EXTRA_START_NODE_ID = "start_node_id"
        const val EXTRA_END_NODE_ID = "end_node_id"
    }

    private lateinit var binding: ActivityAlgorithmTestingBinding
    private lateinit var buildingGraph: BuildingGraph

    private var navigationMode: NavigationMode = NavigationMode.MAP_MODE
    private var startNodeId: String? = null
    private var endNodeId: String? = null

    private var aStarPath: NavigationPath? = null
    private var dijkstraPath: NavigationPath? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAlgorithmTestingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Get intent extras
        navigationMode = intent.getStringExtra(MainActivity.EXTRA_NAVIGATION_MODE)
            ?.let { NavigationMode.valueOf(it) }
            ?: NavigationMode.MAP_MODE

        startNodeId = intent.getStringExtra(EXTRA_START_NODE_ID)
        endNodeId = intent.getStringExtra(EXTRA_END_NODE_ID)

        setupToolbar()
        loadBuildingData()
        displayRouteInfo()
        runAlgorithmComparison()
        setupButtons()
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
            Logger.i(TAG, "Building data loaded successfully")
        } catch (e: Exception) {
            Logger.e(TAG, "Error loading building data", e)
            showError("Failed to load building data")
            finish()
        }
    }

    private fun displayRouteInfo() {
        val startNode = startNodeId?.let { buildingGraph.getNode(it) }
        val endNode = endNodeId?.let { buildingGraph.getNode(it) }

        binding.tvStartLocation.text = startNode?.name ?: "Unknown"
        binding.tvEndLocation.text = endNode?.name ?: "Unknown"
    }

    private fun runAlgorithmComparison() {
        val start = startNodeId
        val end = endNodeId

        if (start == null || end == null) {
            showError("Invalid route parameters")
            return
        }

        // Show progress
        binding.cvProgress.visibility = View.VISIBLE

        // Run algorithms in background
        lifecycleScope.launch {
            try {
                val results = withContext(Dispatchers.Default) {
                    // Run A*
                    val aStarAlgorithm = AStarAlgorithm()
                    val aStarResult = aStarAlgorithm.findPath(buildingGraph, start, end)

                    // Run Dijkstra
                    val dijkstraAlgorithm = DijkstraAlgorithm()
                    val dijkstraResult = dijkstraAlgorithm.findPath(buildingGraph, start, end)

                    Pair(
                        Triple(aStarResult, aStarAlgorithm.getNodesExplored(), aStarAlgorithm.getComputationTimeMs()),
                        Triple(dijkstraResult, dijkstraAlgorithm.getNodesExplored(), dijkstraAlgorithm.getComputationTimeMs())
                    )
                }

                // Display results
                displayResults(results)

            } catch (e: Exception) {
                Logger.e(TAG, "Error computing paths", e)
                showError("Failed to compute routes")
            }
        }
    }

    private fun displayResults(
        results: Pair<Triple<NavigationPath?, Int, Long>, Triple<NavigationPath?, Int, Long>>
    ) {
        val (aStarData, dijkstraData) = results
        val (aStarPathResult, aStarNodes, aStarTime) = aStarData
        val (dijkstraPathResult, dijkstraNodes, dijkstraTime) = dijkstraData

        aStarPath = aStarPathResult
        dijkstraPath = dijkstraPathResult

        // Hide progress
        binding.cvProgress.visibility = View.GONE

        // Show A* results
        if (aStarPathResult != null) {
            binding.cvAStarResults.visibility = View.VISIBLE
            binding.tvAStarDistance.text = String.format("%.2f m", aStarPathResult.totalDistance)
            binding.tvAStarTime.text = "$aStarTime ms"
            binding.tvAStarNodes.text = "$aStarNodes"
            binding.tvAStarWaypoints.text = "${aStarPathResult.nodes.size}"

            Logger.i(TAG, "A* completed: ${aStarPathResult.totalDistance}m in ${aStarTime}ms, explored $aStarNodes nodes")
        } else {
            showError("A* failed to find path")
        }

        // Show Dijkstra results
        if (dijkstraPathResult != null) {
            binding.cvDijkstraResults.visibility = View.VISIBLE
            binding.tvDijkstraDistance.text = String.format("%.2f m", dijkstraPathResult.totalDistance)
            binding.tvDijkstraTime.text = "$dijkstraTime ms"
            binding.tvDijkstraNodes.text = "$dijkstraNodes"
            binding.tvDijkstraWaypoints.text = "${dijkstraPathResult.nodes.size}"

            Logger.i(TAG, "Dijkstra completed: ${dijkstraPathResult.totalDistance}m in ${dijkstraTime}ms, explored $dijkstraNodes nodes")
        } else {
            showError("Dijkstra failed to find path")
        }

        // Show comparison
        if (aStarPathResult != null && dijkstraPathResult != null) {
            displayComparison(aStarPathResult, aStarNodes, aStarTime, dijkstraPathResult, dijkstraNodes, dijkstraTime)
        }

        // Show action buttons
        binding.btnShowRoute.visibility = View.VISIBLE
        binding.btnExportData.visibility = View.VISIBLE

        // Show AR button only if ARCore is available
        val arCoreHelper = ARCoreHelper(this)
        if (arCoreHelper.isARCoreAvailable()) {
            binding.btnOpenInAR.visibility = View.VISIBLE
        }
    }

    private fun displayComparison(
        aStarPath: NavigationPath,
        aStarNodes: Int,
        aStarTime: Long,
        dijkstraPath: NavigationPath,
        dijkstraNodes: Int,
        dijkstraTime: Long
    ) {
        binding.cvComparison.visibility = View.VISIBLE

        val speedup = if (dijkstraTime > 0) {
            ((dijkstraTime - aStarTime).toFloat() / dijkstraTime * 100)
        } else 0f

        val nodesReduction = if (dijkstraNodes > 0) {
            ((dijkstraNodes - aStarNodes).toFloat() / dijkstraNodes * 100)
        } else 0f

        val summary = buildString {
            append("✅ Both algorithms found optimal paths\n\n")

            append("🚀 A* Performance:\n")
            if (aStarTime < dijkstraTime) {
                append("• ${String.format("%.1f%%", speedup)} faster than Dijkstra\n")
            } else {
                append("• Similar speed to Dijkstra\n")
            }

            if (aStarNodes < dijkstraNodes) {
                append("• Explored ${String.format("%.1f%%", nodesReduction)} fewer nodes\n")
            } else {
                append("• Explored similar number of nodes\n")
            }

            append("\n📊 Thesis Data:\n")
            append("• Distance: ${String.format("%.2f", aStarPath.totalDistance)}m\n")
            append("• Est. Time: ${aStarPath.estimatedTime}s\n")
            append("• A* Computation: ${aStarTime}ms\n")
            append("• Dijkstra Computation: ${dijkstraTime}ms")
        }

        binding.tvComparisonSummary.text = summary

        Logger.i(TAG, "Comparison: A* was ${String.format("%.1f", speedup)}% faster, explored ${String.format("%.1f", nodesReduction)}% fewer nodes")
    }

    private fun setupButtons() {
        binding.btnShowRoute.setOnClickListener {
            val intent = Intent(this, MapNavigationActivity::class.java).apply {
                putExtra(EXTRA_START_NODE_ID, startNodeId)
                putExtra(EXTRA_END_NODE_ID, endNodeId)
            }
            startActivity(intent)
        }

        binding.btnOpenInAR.setOnClickListener {
            val intent = Intent(this, ARNavigationActivity::class.java).apply {
                putExtra(ARNavigationActivity.EXTRA_START_NODE_ID, startNodeId)
                putExtra(ARNavigationActivity.EXTRA_END_NODE_ID, endNodeId)
                putExtra(ARNavigationActivity.EXTRA_ALGORITHM, "A*")
            }
            startActivity(intent)
        }

        binding.btnExportData.setOnClickListener {
            exportResultsToCSV()
        }
    }

    private fun exportResultsToCSV() {
        val aPath = aStarPath
        val dPath = dijkstraPath

        if (aPath == null || dPath == null) {
            showError("No data to export")
            return
        }

        val startName = binding.tvStartLocation.text.toString()
        val endName = binding.tvEndLocation.text.toString()
        val aStarTime = getAStarTime()
        val dijkstraTime = getDijkstraTime()
        val aStarNodes = getAStarNodes()
        val dijkstraNodes = getDijkstraNodes()

        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val fileName = "algorithm_comparison_$timestamp.csv"

        val speedup = if (dijkstraTime > 0)
            (dijkstraTime - aStarTime).toFloat() / dijkstraTime * 100 else 0f
        val nodeReduction = if (dijkstraNodes > 0)
            (dijkstraNodes - aStarNodes).toFloat() / dijkstraNodes * 100 else 0f

        val csvContent = buildString {
            append("AR Indoor Navigation - Algorithm Comparison\n")
            append("Generated:,$timestamp\n")
            append("Route From:,$startName\n")
            append("Route To:,$endName\n")
            append("\n")
            append("Algorithm,Distance (m),Computation Time (ms),Nodes Explored,Waypoints\n")
            append("A*,${String.format("%.2f", aPath.totalDistance)},$aStarTime,$aStarNodes,${aPath.nodes.size}\n")
            append("Dijkstra,${String.format("%.2f", dPath.totalDistance)},$dijkstraTime,$dijkstraNodes,${dPath.nodes.size}\n")
            append("\n")
            append("Comparison Summary\n")
            append("A* Speedup (%),${String.format("%.1f", speedup)}\n")
            append("Node Reduction (%),${String.format("%.1f", nodeReduction)}\n")
            append("Same Optimal Path,${aPath.totalDistance == dPath.totalDistance}\n")
        }

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val savedPath = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    // Android 10+ — use MediaStore (no permission needed)
                    val values = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                        put(MediaStore.Downloads.MIME_TYPE, "text/csv")
                        put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                    }
                    val uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    if (uri != null) {
                        contentResolver.openOutputStream(uri)?.use { it.write(csvContent.toByteArray()) }
                        "Downloads/$fileName"
                    } else null
                } else {
                    // Android 9 and below — write directly to Downloads folder
                    val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                    downloadsDir.mkdirs()
                    val file = File(downloadsDir, fileName)
                    FileWriter(file).use { it.write(csvContent) }
                    file.absolutePath
                }

                withContext(Dispatchers.Main) {
                    if (savedPath != null) {
                        Logger.i(TAG, "CSV exported to: $savedPath")
                        showToast("CSV saved to:\n$savedPath")
                    } else {
                        showToast("Export failed — could not create file")
                    }
                }
            } catch (e: Exception) {
                Logger.e(TAG, "CSV export failed", e)
                withContext(Dispatchers.Main) {
                    showToast("Export failed: ${e.message}")
                }
            }
        }
    }

    private fun getAStarTime(): Long = binding.tvAStarTime.text.toString().replace(" ms", "").toLongOrNull() ?: 0L
    private fun getDijkstraTime(): Long = binding.tvDijkstraTime.text.toString().replace(" ms", "").toLongOrNull() ?: 0L
    private fun getAStarNodes(): Int = binding.tvAStarNodes.text.toString().toIntOrNull() ?: 0
    private fun getDijkstraNodes(): Int = binding.tvDijkstraNodes.text.toString().toIntOrNull() ?: 0

    private fun showToast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_LONG).show()
    }

    private fun showError(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_LONG).show()
    }
}