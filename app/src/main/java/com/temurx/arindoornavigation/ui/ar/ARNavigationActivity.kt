package com.temurx.arindoornavigation.ui.ar

import android.Manifest
import android.content.ContentValues
import android.content.pm.PackageManager
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.ar.core.*
import com.google.ar.core.exceptions.*
import com.temurx.arindoornavigation.R
import com.temurx.arindoornavigation.data.local.BuildingDataParser
import com.temurx.arindoornavigation.data.models.BuildingGraph
import com.temurx.arindoornavigation.data.models.BuildingNode
import com.temurx.arindoornavigation.data.models.NavigationPath
import com.temurx.arindoornavigation.domain.alignment.BearingStateMachine
import com.temurx.arindoornavigation.domain.alignment.DirectionMonitor
import com.temurx.arindoornavigation.domain.alignment.FrameAlignment
import com.temurx.arindoornavigation.domain.pathfinding.AStarAlgorithm
import com.temurx.arindoornavigation.domain.pathfinding.DijkstraAlgorithm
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
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.atan2
import kotlin.math.sqrt

/**
 * AR Navigation Activity — world-anchored path using calibrated alignment.
 *
 * Flow
 * ----
 * 1. User lands here with startNodeId + endNodeId from DestinationSelection.
 * 2. We load the building graph and run both Dijkstra and A* for comparison.
 * 3. The GL surface starts the ARCore session.
 * 4. A full-screen CALIBRATION overlay appears: "Stand at <start node>, face
 *    the primary reference direction, tap Start Navigation."
 *    — This is required because ARCore's world frame starts with an arbitrary
 *      yaw (whichever way the phone was pointing when tracking began) and we
 *      must align that to the building graph's frame before any bearing math
 *      is meaningful.
 * 5. On tap, we capture `frame.camera.pose` and build a FrameAlignment object
 *    (see domain/alignment/FrameAlignment.kt for the math).
 * 6. Every frame after that:
 *       a. Project each upcoming waypoint's building-frame position through
 *          the alignment transform and then through ARCore's view+projection
 *          matrices to get a correct 2D screen coordinate.
 *       b. Compute the signed bearing from the device's forward vector (in
 *          the building frame) to the vector toward the next waypoint.
 *       c. Feed that bearing into BearingStateMachine (4 states with
 *          hysteresis).
 *       d. Feed the distance-to-next into DirectionMonitor (wrong-way trend).
 *       e. Hand everything to WaypointOverlayView.updateFrame().
 */
class ARNavigationActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "ARNavigation"
        private const val CAMERA_PERMISSION_CODE = 201
        const val EXTRA_START_NODE_ID = "ar_start_node_id"
        const val EXTRA_END_NODE_ID = "ar_end_node_id"
        const val EXTRA_ALGORITHM = "ar_algorithm"

        /** Advance to next waypoint when within this many meters. */
        private const val WAYPOINT_REACH_DISTANCE = 1.5f
    }

    // ── Views ───────────────────────────────────────────────────────────
    private lateinit var glSurfaceView: GLSurfaceView
    private lateinit var overlayView: WaypointOverlayView
    private lateinit var tvStatus: android.widget.TextView
    private lateinit var tvInstruction: android.widget.TextView
    private lateinit var tvAlgorithmBadge: android.widget.TextView
    private lateinit var tvTrackingWarning: android.widget.TextView
    private lateinit var cvTrackingStatus: View
    private lateinit var tvDistance: android.widget.TextView
    private lateinit var tvETA: android.widget.TextView
    private lateinit var tvFloor: android.widget.TextView
    private lateinit var tvWaypointCounter: android.widget.TextView
    private lateinit var waypointProgress: View
    private lateinit var arrivalOverlay: View
    private lateinit var tvArrivalDestination: android.widget.TextView
    private lateinit var tvArrivalAStarTime: android.widget.TextView
    private lateinit var tvArrivalDijkstraTime: android.widget.TextView
    private lateinit var tvArrivalAStarNodes: android.widget.TextView
    private lateinit var tvArrivalDijkstraNodes: android.widget.TextView
    private lateinit var tvArrivalAStarDist: android.widget.TextView
    private lateinit var tvArrivalDijkstraDist: android.widget.TextView
    private lateinit var tvArrivalComparisonSummary: android.widget.TextView
    private lateinit var btnArrivalExportCSV: View
    private lateinit var btnBack: View
    private lateinit var btnFinish: View
    private lateinit var cvLiveStats: View
    private lateinit var tvLiveAStarTime: android.widget.TextView
    private lateinit var tvLiveDijkstraTime: android.widget.TextView
    private lateinit var tvLiveAStarNodes: android.widget.TextView
    private lateinit var tvLiveDijkstraNodes: android.widget.TextView
    private lateinit var tvLiveAStarDist: android.widget.TextView
    private lateinit var tvLiveDijkstraDist: android.widget.TextView
    private lateinit var tvLiveStatsSummary: android.widget.TextView
    private lateinit var btnLiveExportCSV: View
    private lateinit var btnARStats: View

    // Calibration overlay views (added in the new XML)
    private lateinit var calibrationOverlay: View
    private lateinit var tvCalibrationTitle: android.widget.TextView
    private lateinit var tvCalibrationInstruction: android.widget.TextView
    private lateinit var btnCalibrationStart: View
    private lateinit var btnCalibrationRecenter: View

    // ── ARCore ──────────────────────────────────────────────────────────
    private var arSession: Session? = null
    private var displayRotationHelper: DisplayRotationHelper? = null
    private var backgroundRenderer: CameraBackgroundRenderer? = null
    private var sessionPaused = false

    // ── Navigation data ─────────────────────────────────────────────────
    private lateinit var buildingGraph: BuildingGraph
    private var navigationPath: NavigationPath? = null
    private var nextWaypointIndex = 0
    private var startNodeId: String? = null
    private var endNodeId: String? = null
    private var algorithmUsed: String = "A*"

    // Algorithm comparison
    private var aStarTimeMs: Long = 0L
    private var dijkstraTimeMs: Long = 0L
    private var aStarNodesExplored: Int = 0
    private var dijkstraNodesExplored: Int = 0
    private var dijkstraPath: NavigationPath? = null

    // ── Frame projection ────────────────────────────────────────────────
    private var viewportWidth = 1
    private var viewportHeight = 1
    private val viewMatrix = FloatArray(16)
    private val projMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val worldPoint = FloatArray(4)
    private val clipPoint = FloatArray(4)

    // ── Alignment + UX state ────────────────────────────────────────────
    @Volatile
    private var alignment: FrameAlignment? = null
    @Volatile
    private var pendingCalibration: Boolean = false
    private val bearingMachine = BearingStateMachine()
    private val directionMonitor = DirectionMonitor()
    private var lastWrongWayAt: Long = 0L

    // ── Lifecycle ───────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContentView(R.layout.activity_ar_navigation)

        startNodeId = intent.getStringExtra(EXTRA_START_NODE_ID)
        endNodeId = intent.getStringExtra(EXTRA_END_NODE_ID)
        algorithmUsed = intent.getStringExtra(EXTRA_ALGORITHM) ?: "A*"

        bindViews()
        tvAlgorithmBadge.text = algorithmUsed

        if (!hasCameraPermission()) {
            requestCameraPermission()
            return
        }

        loadNavigationData()
        initAR()
        showCalibrationPrompt()
    }

    override fun onResume() {
        super.onResume()
        if (!hasCameraPermission()) return
        try {
            arSession?.resume()
            if (::glSurfaceView.isInitialized) glSurfaceView.onResume()
            sessionPaused = false
        } catch (e: Exception) {
            Logger.e(TAG, "Failed to resume AR session", e)
            showARUnavailable()
        }
    }

    override fun onPause() {
        super.onPause()
        sessionPaused = true
        if (::glSurfaceView.isInitialized) glSurfaceView.onPause()
        arSession?.pause()
    }

    override fun onDestroy() {
        displayRotationHelper?.unregister()
        arSession?.close()
        arSession = null
        super.onDestroy()
    }

    // ── View Binding ────────────────────────────────────────────────────

    private fun bindViews() {
        glSurfaceView = findViewById(R.id.glSurfaceViewAR)
        overlayView = findViewById(R.id.arOverlayView)
        tvStatus = findViewById(R.id.tvARStatus)
        tvInstruction = findViewById(R.id.tvARInstruction)
        tvAlgorithmBadge = findViewById(R.id.tvARAlgorithmBadge)
        tvTrackingWarning = findViewById(R.id.tvARTrackingWarning)
        cvTrackingStatus = findViewById(R.id.cvTrackingStatus)
        tvDistance = findViewById(R.id.tvARDistance)
        tvETA = findViewById(R.id.tvARETA)
        tvFloor = findViewById(R.id.tvARFloor)
        tvWaypointCounter = findViewById(R.id.tvWaypointCounter)
        waypointProgress = findViewById(R.id.waypointProgress)
        arrivalOverlay = findViewById(R.id.arrivalOverlay)
        tvArrivalDestination = findViewById(R.id.tvArrivalDestination)
        tvArrivalAStarTime = findViewById(R.id.tvArrivalAStarTime)
        tvArrivalDijkstraTime = findViewById(R.id.tvArrivalDijkstraTime)
        tvArrivalAStarNodes = findViewById(R.id.tvArrivalAStarNodes)
        tvArrivalDijkstraNodes = findViewById(R.id.tvArrivalDijkstraNodes)
        tvArrivalAStarDist = findViewById(R.id.tvArrivalAStarDist)
        tvArrivalDijkstraDist = findViewById(R.id.tvArrivalDijkstraDist)
        tvArrivalComparisonSummary = findViewById(R.id.tvArrivalComparisonSummary)
        btnArrivalExportCSV = findViewById(R.id.btnArrivalExportCSV)
        btnBack = findViewById(R.id.btnARBack)
        btnFinish = findViewById(R.id.btnFinish)

        cvLiveStats = findViewById(R.id.cvLiveStats)
        tvLiveAStarTime = findViewById(R.id.tvLiveAStarTime)
        tvLiveDijkstraTime = findViewById(R.id.tvLiveDijkstraTime)
        tvLiveAStarNodes = findViewById(R.id.tvLiveAStarNodes)
        tvLiveDijkstraNodes = findViewById(R.id.tvLiveDijkstraNodes)
        tvLiveAStarDist = findViewById(R.id.tvLiveAStarDist)
        tvLiveDijkstraDist = findViewById(R.id.tvLiveDijkstraDist)
        tvLiveStatsSummary = findViewById(R.id.tvLiveStatsSummary)
        btnLiveExportCSV = findViewById(R.id.btnLiveExportCSV)
        btnARStats = findViewById(R.id.btnARStats)

        calibrationOverlay = findViewById(R.id.calibrationOverlay)
        tvCalibrationTitle = findViewById(R.id.tvCalibrationTitle)
        tvCalibrationInstruction = findViewById(R.id.tvCalibrationInstruction)
        btnCalibrationStart = findViewById(R.id.btnCalibrationStart)
        btnCalibrationRecenter = findViewById(R.id.btnCalibrationRecenter)

        btnBack.setOnClickListener { finish() }
        btnFinish.setOnClickListener { finish() }
        btnArrivalExportCSV.setOnClickListener { exportComparisonCSV() }
        btnLiveExportCSV.setOnClickListener { exportComparisonCSV() }
        btnARStats.setOnClickListener { toggleLiveStats() }
        btnCalibrationStart.setOnClickListener { captureCalibration() }
        btnCalibrationRecenter.setOnClickListener {
            // Re-open the calibration UI mid-navigation to redo alignment.
            alignment = null
            bearingMachine.reset()
            directionMonitor.reset()
            showCalibrationPrompt()
        }
    }

    // ── Navigation Data Loading ─────────────────────────────────────────

    private fun loadNavigationData() {
        try {
            val parser = BuildingDataParser(this)
            buildingGraph = parser.loadBuildingData(R.raw.building_data)

            val start = buildingGraph.getNode(startNodeId ?: "") ?: run {
                showError("Start location not found"); return
            }
            val end = buildingGraph.getNode(endNodeId ?: "") ?: run {
                showError("Destination not found"); return
            }

            val aStarAlgo = AStarAlgorithm()
            val dijkstraAlgo = DijkstraAlgorithm()
            val aStarResult = aStarAlgo.findPath(buildingGraph, start.id, end.id)
            val dijkstraResult = dijkstraAlgo.findPath(buildingGraph, start.id, end.id)

            aStarTimeMs = aStarAlgo.getComputationTimeMs()
            aStarNodesExplored = aStarAlgo.getNodesExplored()
            dijkstraTimeMs = dijkstraAlgo.getComputationTimeMs()
            dijkstraNodesExplored = dijkstraAlgo.getNodesExplored()
            dijkstraPath = dijkstraResult

            navigationPath = if (algorithmUsed == "Dijkstra") dijkstraResult else aStarResult

            navigationPath?.let { path ->
                tvStatus.text = "AR Navigation"
                tvDistance.text = String.format("%.1f m", path.totalDistance)
                tvETA.text = "${path.estimatedTime} s"
                tvFloor.text = "${start.floor}"
                waypointProgress.visibility = View.VISIBLE
                tvWaypointCounter.text = "Waypoint 1 / ${path.nodes.size}"
                tvArrivalDestination.text = end.name
                Logger.i(TAG, "AR path loaded: ${path.nodes.size} waypoints")
            } ?: showError("No path found between locations")
        } catch (e: Exception) {
            Logger.e(TAG, "Error loading navigation data", e)
            showError("Failed to load building data")
        }
    }

    // ── Calibration ──────────────────────────────────────────────────────

    private fun showCalibrationPrompt() {
        val start = buildingGraph.getNode(startNodeId ?: "")
        val end = buildingGraph.getNode(endNodeId ?: "")
        tvCalibrationTitle.text = "Calibrate AR"
        val name = start?.name ?: "the start location"
        tvCalibrationInstruction.text =
            "Stand at $name.\n\n" +
            "Point the phone straight ahead in the direction you would normally walk " +
            "toward ${end?.name ?: "your destination"}.\n\n" +
            "Hold the phone vertically, chest-high, then tap Start."
        calibrationOverlay.visibility = View.VISIBLE
    }

    /**
     * Schedules a calibration capture on the next GL-thread frame.
     *
     * We cannot call `session.update()` from the UI thread — it is only safe
     * from the GL rendering thread. Instead, we raise a flag that
     * `processARFrame()` (which runs on the GL thread) picks up and handles
     * on the next frame.
     */
    private fun captureCalibration() {
        if (arSession == null) {
            Toast.makeText(this, "AR not ready yet", Toast.LENGTH_SHORT).show()
            return
        }
        pendingCalibration = true
    }

    /**
     * Actually builds the FrameAlignment from the current frame. Called from
     * the GL thread inside `processARFrame()`.
     */
    private fun performCalibration(frame: Frame) {
        val start = buildingGraph.getNode(startNodeId ?: "") ?: return
        if (frame.camera.trackingState != TrackingState.TRACKING) {
            runOnUiThread {
                Toast.makeText(
                    this, "Move the phone slowly to let ARCore find features first…",
                    Toast.LENGTH_SHORT
                ).show()
            }
            return
        }
        val pose = frame.camera.pose
        val camYaw = FrameAlignment.extractYawFromPose(
            pose.qx(), pose.qy(), pose.qz(), pose.qw()
        )
        alignment = FrameAlignment.fromCalibration(
            buildingX = start.position.x,
            buildingY = start.position.y,
            buildingZ = start.position.z,
            arcoreCamX = pose.tx(),
            arcoreCamY = pose.ty(),
            arcoreCamZ = pose.tz(),
            arcoreCamYawRad = camYaw,
        )
        bearingMachine.reset()
        directionMonitor.reset()
        nextWaypointIndex = 0
        pendingCalibration = false
        Logger.i(
            TAG, "Calibrated: originX=${alignment?.originX} originZ=${alignment?.originZ} " +
                "yawDeg=${Math.toDegrees(alignment?.yawRadians?.toDouble() ?: 0.0)}"
        )
        runOnUiThread {
            calibrationOverlay.visibility = View.GONE
            Toast.makeText(this, "Calibrated — navigating", Toast.LENGTH_SHORT).show()
        }
    }

    // ── AR Session ──────────────────────────────────────────────────────

    private fun initAR() {
        val helper = ARCoreHelper(this)
        if (helper.checkARCoreAvailability() != ARCoreHelper.ARCoreStatus.READY) {
            showARUnavailable(); return
        }
        createARSession()
        setupGLSurfaceView()
    }

    private fun createARSession() {
        try {
            arSession = Session(this)
            val config = Config(arSession).apply {
                updateMode = Config.UpdateMode.LATEST_CAMERA_IMAGE
                planeFindingMode = Config.PlaneFindingMode.HORIZONTAL_AND_VERTICAL
                focusMode = Config.FocusMode.AUTO
            }
            arSession?.configure(config)
            displayRotationHelper = DisplayRotationHelper(this)
        } catch (e: UnavailableArcoreNotInstalledException) {
            Logger.w(TAG, "ARCore not installed"); showARUnavailable()
        } catch (e: UnavailableDeviceNotCompatibleException) {
            Logger.w(TAG, "Device not compatible"); showARUnavailable()
        } catch (e: Exception) {
            Logger.e(TAG, "AR session creation failed", e); showARUnavailable()
        }
    }

    private fun setupGLSurfaceView() {
        glSurfaceView.apply {
            preserveEGLContextOnPause = true
            setEGLContextClientVersion(2)
            setRenderer(ARGLRenderer())
            renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
        }
    }

    // ── AR Frame Processing ─────────────────────────────────────────────

    private fun processARFrame(frame: Frame) {
        val camera = frame.camera
        val tracking = camera.trackingState

        runOnUiThread {
            when (tracking) {
                TrackingState.TRACKING -> cvTrackingStatus.visibility = View.GONE
                TrackingState.PAUSED -> {
                    cvTrackingStatus.visibility = View.VISIBLE
                    tvTrackingWarning.text = "Scanning environment..."
                }
                TrackingState.STOPPED -> {
                    cvTrackingStatus.visibility = View.VISIBLE
                    tvTrackingWarning.text = "Tracking lost - move slowly"
                    tvTrackingWarning.setTextColor(
                        ContextCompat.getColor(this, R.color.ar_tracking_lost)
                    )
                }
            }
        }

        if (tracking != TrackingState.TRACKING) return

        // If the user tapped Start on the calibration overlay, capture the
        // alignment from this frame before we do anything else.
        if (pendingCalibration) {
            performCalibration(frame)
            return
        }

        // Cache the view/projection matrices for this frame — we'll use them
        // to project building-frame waypoints to screen space.
        camera.getViewMatrix(viewMatrix, 0)
        camera.getProjectionMatrix(projMatrix, 0, 0.1f, 100f)
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

        var align = alignment ?: return  // Wait for calibration before rendering
        val path = navigationPath ?: return

        // ── Floor-plane snapping ────────────────────────────────────
        // Use ARCore's detected horizontal planes to find the REAL floor Y
        // instead of relying on the eye-height guess from calibration.
        // This is the single most important fix for "path floating above
        // the floor": the detected plane's Y IS the floor surface.
        for (plane in frame.getUpdatedTrackables(Plane::class.java)) {
            if (plane.type == Plane.Type.HORIZONTAL_UPWARD_FACING &&
                plane.trackingState == TrackingState.TRACKING
            ) {
                val detectedFloorY = plane.centerPose.ty()
                // Only update if the difference is significant (>5cm) to
                // avoid jitter from noisy plane estimates.
                if (kotlin.math.abs(align.originY - detectedFloorY) > 0.05f) {
                    align = FrameAlignment(
                        align.originX, detectedFloorY, align.originZ, align.yawRadians
                    )
                    alignment = align  // persist for next frame
                    Logger.d(TAG, "Floor Y snapped to detected plane: $detectedFloorY")
                }
                break  // use the first good floor plane
            }
        }

        if (nextWaypointIndex >= path.nodes.size) {
            runOnUiThread { showArrival() }
            return
        }

        // Device position in the ARCore world frame
        val devPose = camera.pose
        val devX = devPose.tx()
        val devY = devPose.ty()
        val devZ = devPose.tz()

        // Convert device position back into the building frame for
        // distance-to-next computation and wrong-direction detection.
        val devBuilding = align.arcoreToBuilding(devX, devY, devZ)
        val devBx = devBuilding[0]; val devBz = devBuilding[2]

        // Distance to next waypoint (building-frame planar distance)
        val next = path.nodes[nextWaypointIndex]
        var dx = next.position.x - devBx
        var dz = next.position.z - devBz
        var distNext = sqrt(dx * dx + dz * dz)

        if (distNext < WAYPOINT_REACH_DISTANCE) {
            nextWaypointIndex++
            directionMonitor.reset()
            if (nextWaypointIndex >= path.nodes.size) {
                runOnUiThread { showArrival() }
                return
            }
            val nw = path.nodes[nextWaypointIndex]
            dx = nw.position.x - devBx
            dz = nw.position.z - devBz
            distNext = sqrt(dx * dx + dz * dz)
            runOnUiThread {
                tvWaypointCounter.text = "Waypoint ${nextWaypointIndex + 1} / ${path.nodes.size}"
                tvFloor.text = "${nw.floor}"
            }
        }

        // Device heading in building frame: take the camera's forward vector,
        // rotate it by the inverse-alignment yaw, and compute atan2.
        val camYaw = FrameAlignment.extractYawFromPose(
            devPose.qx(), devPose.qy(), devPose.qz(), devPose.qw()
        )
        val buildingYaw = align.arcoreYawToBuildingYaw(camYaw)

        // Bearing from device position to next waypoint in building frame
        val targetBearing = atan2(dx, dz)
        val relBearingRad = FrameAlignment.normalizeRad(targetBearing - buildingYaw)
        val relBearingDeg = Math.toDegrees(relBearingRad.toDouble()).toFloat()

        val nowMs = System.currentTimeMillis()
        val stateNow = bearingMachine.update(relBearingDeg, nowMs)
        val wrongWay = directionMonitor.update(distNext, nowMs)
        if (wrongWay) lastWrongWayAt = nowMs
        val warningActive = (nowMs - lastWrongWayAt) < 5000L

        // Project upcoming waypoints to screen space using ARCore's matrices.
        // Show only 4 waypoints ahead (not 8) to keep the path short, clear,
        // and visually accurate — longer segments accumulate projection error
        // and can visually cut through furniture/walls.
        val upcoming = path.nodes
            .drop(nextWaypointIndex)
            .take(4)
        val projected = projectWaypointsToScreen(upcoming, align, devBx, devBz)

        // Total remaining distance from current device position
        var totalRemaining = distNext
        for (i in 1 until upcoming.size) {
            val a = upcoming[i - 1].position
            val b = upcoming[i].position
            val ddx = b.x - a.x; val ddz = b.z - a.z
            totalRemaining += sqrt(ddx * ddx + ddz * ddz)
        }

        val destName = buildingGraph.getNode(endNodeId ?: "")?.name ?: ""
        val floor = next.floor

        val camYawDeg = Math.toDegrees(camYaw.toDouble()).toFloat()

        val directionLabel = when (stateNow) {
            BearingStateMachine.State.ON_TRACK -> "Go straight"
            BearingStateMachine.State.DRIFTING -> if (relBearingDeg >= 0) "Bear right" else "Bear left"
            BearingStateMachine.State.OFF_AXIS -> if (relBearingDeg >= 0) "Turn right" else "Turn left"
            BearingStateMachine.State.WRONG_WAY -> "Turn around"
        }

        runOnUiThread {
            overlayView.updateFrame(
                projectedWaypoints = projected,
                state = stateNow,
                signedBearingDeg = relBearingDeg,
                instructionText = directionLabel,
                distanceToNext = distNext,
                totalDistanceRemaining = totalRemaining,
                deviceYawDeg = camYawDeg,
                floor = floor,
                destination = destName,
                wrongWayWarning = warningActive,
            )
            tvDistance.text = String.format("%.1f m", distNext)
            val etaSeconds = (distNext / 1.4f).toInt()
            tvETA.text = if (etaSeconds < 60) "${etaSeconds}s" else "${etaSeconds / 60} min"
            tvInstruction.text = "$directionLabel — ${next.name}"
        }
    }

    /**
     * Projects each waypoint from the building frame to 2D screen space as a
     * triplet of (center, left edge, right edge) points. This is the key
     * rendering primitive: by projecting TRUE 3D edge points of a fixed-width
     * ribbon through ARCore's view+projection matrix, the resulting polygon
     * in screen space has CORRECT perspective foreshortening. Near waypoints
     * get a wide left/right spread; far waypoints get a narrow spread; the
     * path tapers properly toward the horizon.
     *
     * Pipeline for each 3D point:
     *   1. building → ARCore world via FrameAlignment.buildingToArcore()
     *   2. ARCore → clip via vpMatrix (view * projection)
     *   3. perspective divide → NDC
     *   4. NDC → pixels via viewport
     *
     * Left/right offsets are computed in the BUILDING frame on the floor
     * (XZ plane), perpendicular to the path's local tangent, half a width
     * in each direction. The tangent is averaged between incoming and
     * outgoing segments at interior vertices to produce clean miter joins.
     */
    private fun projectWaypointsToScreen(
        nodes: List<BuildingNode>,
        align: FrameAlignment,
        devBx: Float,
        devBz: Float,
    ): List<WaypointOverlayView.ScreenWaypoint> {
        val pathHalfWidthMeters = 0.25f  // 0.5 m wide floor ribbon (narrower = cleaner)
        val out = ArrayList<WaypointOverlayView.ScreenWaypoint>(nodes.size + 1)

        // Step 1: build the list of 3D building-frame points along the path,
        // prepended with an anchor point ~0.8 m in front of the user so the
        // path visually emerges from just ahead of their feet.
        val buildingPts = ArrayList<FloatArray>(nodes.size + 1)
        if (nodes.isNotEmpty()) {
            val first = nodes[0].position
            val dx = first.x - devBx
            val dz = first.z - devBz
            val len = sqrt(dx * dx + dz * dz).coerceAtLeast(0.0001f)
            val anchorDist = 0.8f.coerceAtMost(len * 0.4f)
            val ax = devBx + (dx / len) * anchorDist
            val az = devBz + (dz / len) * anchorDist
            // Anchor Y matches the first waypoint's floor so the ribbon starts
            // on the ground of the user's current floor.
            buildingPts.add(floatArrayOf(ax, first.y, az))
        }
        for (node in nodes) {
            buildingPts.add(floatArrayOf(node.position.x, node.position.y, node.position.z))
        }

        val n = buildingPts.size
        if (n == 0) return out

        // Step 2: for each point, compute a perpendicular vector in the floor
        // plane (XZ only — Y offset is zero so the ribbon is level with the
        // floor), offset left/right by the half-width, and project all three
        // (center, left, right) points to screen space.
        for (i in 0 until n) {
            val p = buildingPts[i]
            val prev = if (i > 0) buildingPts[i - 1] else p
            val next = if (i < n - 1) buildingPts[i + 1] else p

            // Tangent averaged across neighbours for smooth miter joins
            val tx = next[0] - prev[0]
            val tz = next[2] - prev[2]
            val tlen = sqrt(tx * tx + tz * tz).coerceAtLeast(0.0001f)
            val ntx = tx / tlen
            val ntz = tz / tlen

            // Perpendicular on the XZ plane (rotate 90°): (-ntz, 0, ntx)
            val perpX = -ntz
            val perpZ = ntx

            val leftBx = p[0] + perpX * pathHalfWidthMeters
            val leftBz = p[2] + perpZ * pathHalfWidthMeters
            val rightBx = p[0] - perpX * pathHalfWidthMeters
            val rightBz = p[2] - perpZ * pathHalfWidthMeters

            val cp = projectOne(p[0], p[1], p[2], align)
            val lp = projectOne(leftBx, p[1], leftBz, align)
            val rp = projectOne(rightBx, p[1], rightBz, align)

            val ddx = p[0] - devBx
            val ddz = p[2] - devBz
            val planarDist = sqrt(ddx * ddx + ddz * ddz)

            if (cp == null || lp == null || rp == null) {
                // Behind the camera or at near plane — record an off-screen
                // marker so the overlay can skip this segment.
                out.add(
                    WaypointOverlayView.ScreenWaypoint(
                        cx = 0f, cy = 0f,
                        lx = 0f, ly = 0f,
                        rx = 0f, ry = 0f,
                        distanceMeters = planarDist,
                        onScreen = false,
                    )
                )
                continue
            }

            out.add(
                WaypointOverlayView.ScreenWaypoint(
                    cx = cp[0], cy = cp[1],
                    lx = lp[0], ly = lp[1],
                    rx = rp[0], ry = rp[1],
                    distanceMeters = planarDist,
                    onScreen = true,
                )
            )
        }
        return out
    }

    /**
     * Projects one building-frame point to pixel coordinates. Returns null
     * if the point is behind the camera (clip w <= 0).
     */
    private fun projectOne(
        bx: Float,
        by: Float,
        bz: Float,
        align: FrameAlignment,
    ): FloatArray? {
        val arc = align.buildingToArcore(bx, by, bz)
        worldPoint[0] = arc[0]
        worldPoint[1] = arc[1]
        worldPoint[2] = arc[2]
        worldPoint[3] = 1f
        Matrix.multiplyMV(clipPoint, 0, vpMatrix, 0, worldPoint, 0)
        val w = clipPoint[3]
        if (w <= 0.01f) return null
        val ndcX = clipPoint[0] / w
        val ndcY = clipPoint[1] / w
        val sx = (ndcX + 1f) * 0.5f * viewportWidth
        val sy = (1f - ndcY) * 0.5f * viewportHeight
        return floatArrayOf(sx, sy)
    }

    // ── Live Stats Panel ─────────────────────────────────────────────────

    private fun toggleLiveStats() {
        if (cvLiveStats.visibility == View.VISIBLE) {
            cvLiveStats.visibility = View.GONE
        } else {
            populateLiveStats()
            cvLiveStats.visibility = View.VISIBLE
        }
    }

    private fun populateLiveStats() {
        val navPath = navigationPath
        val dPath = dijkstraPath
        tvLiveAStarTime.text = "${aStarTimeMs} ms"
        tvLiveDijkstraTime.text = "${dijkstraTimeMs} ms"
        tvLiveAStarNodes.text = "$aStarNodesExplored"
        tvLiveDijkstraNodes.text = "$dijkstraNodesExplored"
        tvLiveAStarDist.text = if (navPath != null) String.format("%.2f m", navPath.totalDistance) else "--"
        tvLiveDijkstraDist.text = if (dPath != null) String.format("%.2f m", dPath.totalDistance) else "--"

        val speedup = if (dijkstraTimeMs > 0)
            (dijkstraTimeMs - aStarTimeMs).toFloat() / dijkstraTimeMs * 100 else 0f
        val nodeReduction = if (dijkstraNodesExplored > 0)
            (dijkstraNodesExplored - aStarNodesExplored).toFloat() / dijkstraNodesExplored * 100 else 0f

        tvLiveStatsSummary.text = when {
            aStarTimeMs < dijkstraTimeMs ->
                "A* was ${String.format("%.1f", speedup)}% faster, " +
                "${String.format("%.1f", nodeReduction)}% fewer nodes explored"
            aStarTimeMs > dijkstraTimeMs ->
                "Dijkstra faster on this route — both found identical optimal path"
            else -> "Both algorithms performed identically"
        }
    }

    // ── Arrival ─────────────────────────────────────────────────────────

    private fun showArrival() {
        overlayView.stopNavigation()
        waypointProgress.visibility = View.GONE
        cvLiveStats.visibility = View.GONE
        tvInstruction.text = "You have arrived!"

        val navPath = navigationPath
        val dPath = dijkstraPath
        tvArrivalAStarTime.text = "${aStarTimeMs} ms"
        tvArrivalDijkstraTime.text = "${dijkstraTimeMs} ms"
        tvArrivalAStarNodes.text = "$aStarNodesExplored"
        tvArrivalDijkstraNodes.text = "$dijkstraNodesExplored"
        tvArrivalAStarDist.text = if (navPath != null) String.format("%.2f", navPath.totalDistance) else "--"
        tvArrivalDijkstraDist.text = if (dPath != null) String.format("%.2f", dPath.totalDistance) else "--"

        val speedup = if (dijkstraTimeMs > 0)
            (dijkstraTimeMs - aStarTimeMs).toFloat() / dijkstraTimeMs * 100 else 0f
        val nodeReduction = if (dijkstraNodesExplored > 0)
            (dijkstraNodesExplored - aStarNodesExplored).toFloat() / dijkstraNodesExplored * 100 else 0f

        tvArrivalComparisonSummary.text = when {
            aStarTimeMs < dijkstraTimeMs ->
                "A* was ${String.format("%.1f", speedup)}% faster and explored " +
                "${String.format("%.1f", nodeReduction)}% fewer nodes than Dijkstra"
            aStarTimeMs > dijkstraTimeMs ->
                "Dijkstra was faster on this short route.\nBoth found the same optimal path."
            else -> "Both algorithms performed identically."
        }

        arrivalOverlay.visibility = View.VISIBLE
    }

    private fun exportComparisonCSV() {
        val navPath = navigationPath
        val dPath = dijkstraPath
        if (navPath == null || dPath == null) {
            Toast.makeText(this, "No comparison data available", Toast.LENGTH_SHORT).show()
            return
        }

        val startNode = buildingGraph.getNode(startNodeId ?: "")
        val endNode = buildingGraph.getNode(endNodeId ?: "")
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val fileName = "ar_algorithm_comparison_$timestamp.csv"

        val speedup = if (dijkstraTimeMs > 0)
            (dijkstraTimeMs - aStarTimeMs).toFloat() / dijkstraTimeMs * 100 else 0f
        val nodeReduction = if (dijkstraNodesExplored > 0)
            (dijkstraNodesExplored - aStarNodesExplored).toFloat() / dijkstraNodesExplored * 100 else 0f

        val csvContent = buildString {
            append("AR Indoor Navigation - Algorithm Comparison (AR Mode)\n")
            append("Generated:,$timestamp\n")
            append("Route From:,${startNode?.name ?: startNodeId}\n")
            append("Route To:,${endNode?.name ?: endNodeId}\n")
            append("Navigation Mode:,AR\n\n")
            append("Algorithm,Distance (m),Computation Time (ms),Nodes Explored,Waypoints\n")
            append("A*,${String.format("%.2f", navPath.totalDistance)},$aStarTimeMs,$aStarNodesExplored,${navPath.nodes.size}\n")
            append("Dijkstra,${String.format("%.2f", dPath.totalDistance)},$dijkstraTimeMs,$dijkstraNodesExplored,${dPath.nodes.size}\n\n")
            append("Comparison Summary\n")
            append("A* Speedup (%),${String.format("%.1f", speedup)}\n")
            append("Node Reduction (%),${String.format("%.1f", nodeReduction)}\n")
            append("Same Optimal Path,${navPath.totalDistance == dPath.totalDistance}\n")
        }

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val savedPath = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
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
                    val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                    downloadsDir.mkdirs()
                    val file = File(downloadsDir, fileName)
                    FileWriter(file).use { it.write(csvContent) }
                    file.absolutePath
                }
                withContext(Dispatchers.Main) {
                    if (savedPath != null) {
                        Toast.makeText(this@ARNavigationActivity, "CSV saved to:\n$savedPath", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(this@ARNavigationActivity, "Export failed", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Logger.e(TAG, "CSV export failed", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@ARNavigationActivity, "Export failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // ── Helpers ─────────────────────────────────────────────────────────

    private fun showError(msg: String) {
        runOnUiThread { Toast.makeText(this, msg, Toast.LENGTH_LONG).show(); finish() }
    }

    private fun showARUnavailable() {
        runOnUiThread {
            Toast.makeText(this, "ARCore unavailable - use Map Mode instead", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    // ── Camera Permission ───────────────────────────────────────────────

    private fun hasCameraPermission() =
        ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED

    private fun requestCameraPermission() {
        ActivityCompat.requestPermissions(
            this, arrayOf(Manifest.permission.CAMERA), CAMERA_PERMISSION_CODE
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<String>, results: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, results)
        if (requestCode == CAMERA_PERMISSION_CODE &&
            results.firstOrNull() == PackageManager.PERMISSION_GRANTED
        ) {
            recreate()
        } else {
            Toast.makeText(this, "Camera permission is required for AR mode", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    // ── OpenGL Renderer ─────────────────────────────────────────────────

    inner class ARGLRenderer : GLSurfaceView.Renderer {

        override fun onSurfaceCreated(gl: GL10, config: EGLConfig) {
            GLES20.glClearColor(0.1f, 0.1f, 0.1f, 1.0f)
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
            val bgRenderer = CameraBackgroundRenderer()
            bgRenderer.createOnGlThread()
            backgroundRenderer = bgRenderer
            arSession?.setCameraTextureName(bgRenderer.getTextureId())
        }

        override fun onSurfaceChanged(gl: GL10, width: Int, height: Int) {
            GLES20.glViewport(0, 0, width, height)
            viewportWidth = width
            viewportHeight = height
            displayRotationHelper?.onSurfaceChanged(width, height)
        }

        override fun onDrawFrame(gl: GL10) {
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
            val session = arSession ?: return
            if (sessionPaused) return
            try {
                displayRotationHelper?.updateSessionIfNeeded(session)
                val frame = session.update()
                backgroundRenderer?.draw(frame)
                processARFrame(frame)
            } catch (e: CameraNotAvailableException) {
                Logger.e(TAG, "Camera not available", e)
                sessionPaused = true
            } catch (e: Exception) {
                Logger.e(TAG, "Error in AR frame", e)
            }
        }
    }
}
