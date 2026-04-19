package com.temurx.arindoornavigation.ar

import com.google.ar.core.Frame
import com.google.ar.core.Plane
import com.google.ar.core.TrackingState
import com.temurx.arindoornavigation.utils.Logger

class MotionTrackingManager {

    companion object {
        private const val TAG = "MotionTracking"
    }

    private var detectedPlanes = mutableListOf<Plane>()
    private var horizontalPlaneDetected = false
    private var verticalPlaneDetected = false

    /**
     * Process AR frame and update tracking information
     */
    fun processFrame(frame: Frame): TrackingInfo {
        val camera = frame.camera

        // Update plane detection
        val currentPlanes = frame.getUpdatedTrackables(Plane::class.java)
        updatePlaneDetection(currentPlanes)

        // Get camera tracking state
        val trackingState = camera.trackingState

        return TrackingInfo(
            isTracking = trackingState == TrackingState.TRACKING,
            trackingState = trackingState,
            planesDetected = detectedPlanes.size,
            hasHorizontalPlane = horizontalPlaneDetected,
            hasVerticalPlane = verticalPlaneDetected,
            trackingFailureReason = getTrackingFailureReason(trackingState)
        )
    }

    /**
     * Update plane detection status
     */
    private fun updatePlaneDetection(planes: Collection<Plane>) {
        detectedPlanes.clear()
        horizontalPlaneDetected = false
        verticalPlaneDetected = false

        planes.forEach { plane ->
            if (plane.trackingState == TrackingState.TRACKING) {
                detectedPlanes.add(plane)

                when (plane.type) {
                    Plane.Type.HORIZONTAL_UPWARD_FACING,
                    Plane.Type.HORIZONTAL_DOWNWARD_FACING -> {
                        horizontalPlaneDetected = true
                    }
                    Plane.Type.VERTICAL -> {
                        verticalPlaneDetected = true
                    }
                }
            }
        }

        if (detectedPlanes.isNotEmpty()) {
            Logger.d(TAG, "Planes detected: ${detectedPlanes.size} (H: $horizontalPlaneDetected, V: $verticalPlaneDetected)")
        }
    }

    /**
     * Get reason for tracking failure
     */
    private fun getTrackingFailureReason(state: TrackingState): String? {
        return when (state) {
            TrackingState.PAUSED -> "Poor lighting or insufficient features. Move slowly and point at textured surfaces."
            TrackingState.STOPPED -> "Tracking lost completely. Restart AR session."
            TrackingState.TRACKING -> null
        }
    }

    /**
     * Check if environment is suitable for AR
     */
    fun isEnvironmentSuitable(): Boolean {
        return horizontalPlaneDetected && detectedPlanes.size >= 2
    }

    /**
     * Get best plane for anchoring
     */
    fun getBestHorizontalPlane(): Plane? {
        return detectedPlanes
            .filter { it.type == Plane.Type.HORIZONTAL_UPWARD_FACING }
            .maxByOrNull { it.extentX * it.extentZ } // Largest plane
    }

    /**
     * Reset tracking data
     */
    fun reset() {
        detectedPlanes.clear()
        horizontalPlaneDetected = false
        verticalPlaneDetected = false
        Logger.i(TAG, "Motion tracking reset")
    }

    data class TrackingInfo(
        val isTracking: Boolean,
        val trackingState: TrackingState,
        val planesDetected: Int,
        val hasHorizontalPlane: Boolean,
        val hasVerticalPlane: Boolean,
        val trackingFailureReason: String?
    )
}