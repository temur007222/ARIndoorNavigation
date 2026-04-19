package com.temurx.arindoornavigation.domain.positioning

import com.google.ar.core.Frame
import com.google.ar.core.Pose
import com.google.ar.core.TrackingState
import com.temurx.arindoornavigation.data.models.Position3D
import com.temurx.arindoornavigation.utils.Logger
import kotlin.math.abs

class ARPositionManager {

    companion object {
        private const val TAG = "ARPositionManager"
        private const val POSITION_SMOOTHING_FACTOR = 0.3f
        private const val MIN_TRACKING_CONFIDENCE = 0.5f
    }

    private var referencePoint: Pose? = null
    private var currentPosition: Position3D? = null
    private var lastValidPosition: Position3D? = null
    private var trackingQuality = TrackingQuality.POOR

    /**
     * Set the reference point (origin) for coordinate system
     * Call this at the starting location
     */
    fun setReferencePoint(pose: Pose) {
        referencePoint = pose
        currentPosition = Position3D(0f, 0f, 0f)
        lastValidPosition = currentPosition
        Logger.i(TAG, "Reference point set at: ${pose.tx()}, ${pose.ty()}, ${pose.tz()}")
    }

    /**
     * Update position from AR frame
     */
    fun updatePosition(frame: Frame): PositionUpdate {
        val camera = frame.camera

        // Check tracking state
        trackingQuality = when (camera.trackingState) {
            TrackingState.TRACKING -> {
                val cameraPose = camera.pose
                updatePositionFromPose(cameraPose)
                TrackingQuality.GOOD
            }
            TrackingState.PAUSED -> {
                Logger.w(TAG, "Tracking paused - limited features or motion too fast")
                TrackingQuality.POOR
            }
            TrackingState.STOPPED -> {
                Logger.e(TAG, "Tracking stopped - fatal error")
                TrackingQuality.LOST
            }
        }

        return PositionUpdate(
            position = currentPosition,
            trackingQuality = trackingQuality,
            hasReferencePoint = referencePoint != null
        )
    }

    /**
     * Calculate position relative to reference point
     */
    private fun updatePositionFromPose(cameraPose: Pose) {
        val reference = referencePoint ?: return

        // Calculate relative position
        val relativeX = cameraPose.tx() - reference.tx()
        val relativeY = cameraPose.ty() - reference.ty()
        val relativeZ = cameraPose.tz() - reference.tz()

        // Apply smoothing to reduce jitter
        val smoothedPosition = if (currentPosition != null) {
            Position3D(
                x = lerp(currentPosition!!.x, relativeX, POSITION_SMOOTHING_FACTOR),
                y = lerp(currentPosition!!.y, relativeY, POSITION_SMOOTHING_FACTOR),
                z = lerp(currentPosition!!.z, relativeZ, POSITION_SMOOTHING_FACTOR)
            )
        } else {
            Position3D(relativeX, relativeY, relativeZ)
        }

        currentPosition = smoothedPosition
        lastValidPosition = smoothedPosition

        Logger.d(TAG, "Position updated: x=${smoothedPosition.x}, y=${smoothedPosition.y}, z=${smoothedPosition.z}")
    }

    /**
     * Linear interpolation for smoothing
     */
    private fun lerp(start: Float, end: Float, fraction: Float): Float {
        return start + (end - start) * fraction
    }

    /**
     * Get current position
     */
    fun getCurrentPosition(): Position3D? = currentPosition

    /**
     * Get last valid position (fallback when tracking is lost)
     */
    fun getLastValidPosition(): Position3D? = lastValidPosition

    /**
     * Check if position is accurate enough for navigation
     */
    fun isPositionReliable(): Boolean {
        return trackingQuality == TrackingQuality.GOOD &&
                currentPosition != null &&
                referencePoint != null
    }

    /**
     * Get distance from current position to target
     */
    fun getDistanceToTarget(target: Position3D): Float? {
        val current = currentPosition ?: return null

        val dx = target.x - current.x
        val dy = target.y - current.y
        val dz = target.z - current.z

        return kotlin.math.sqrt(dx * dx + dy * dy + dz * dz)
    }

    /**
     * Check if user has reached a waypoint
     */
    fun hasReachedWaypoint(waypoint: Position3D, threshold: Float = 1.5f): Boolean {
        val distance = getDistanceToTarget(waypoint)
        return distance != null && distance < threshold
    }

    /**
     * Reset positioning system
     */
    fun reset() {
        referencePoint = null
        currentPosition = null
        lastValidPosition = null
        trackingQuality = TrackingQuality.POOR
        Logger.i(TAG, "Position manager reset")
    }

    /**
     * Get tracking quality
     */
    fun getTrackingQuality(): TrackingQuality = trackingQuality

    enum class TrackingQuality {
        GOOD,      // Tracking normally
        POOR,      // Limited features or fast motion
        LOST       // Tracking completely lost
    }

    data class PositionUpdate(
        val position: Position3D?,
        val trackingQuality: TrackingQuality,
        val hasReferencePoint: Boolean
    )
}