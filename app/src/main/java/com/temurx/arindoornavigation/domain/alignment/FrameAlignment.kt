package com.temurx.arindoornavigation.domain.alignment

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Rigid 2D transform between the building coordinate frame and the ARCore
 * world frame. Both frames share the same +Y = gravity convention, so we only
 * need a 2D yaw rotation on the XZ plane plus an XZ translation.
 *
 * Math
 * ----
 * Let `T_b_a` be this transform. For a building-frame point `p_b = (bx, by, bz)`:
 *
 *   a_x = cos(yaw) * (b_x - ox) + sin(yaw) * (b_z - oz)   (no — see below)
 *
 * More carefully, we store:
 *   - yaw   : rotation to apply to a vector going from building frame to ARCore frame
 *   - (ox, oz) : the ARCore-frame coordinates of the building origin (0,0,0)
 *
 * Then for any building point `(bx, by, bz)`:
 *   ax = ox + cos(yaw)*bx + sin(yaw)*bz
 *   az = oz - sin(yaw)*bx + cos(yaw)*bz
 *   ay = by
 *
 * And the inverse (ARCore → building):
 *   dx = ax - ox
 *   dz = az - oz
 *   bx =  cos(yaw)*dx - sin(yaw)*dz
 *   bz =  sin(yaw)*dx + cos(yaw)*dz
 *   by = ay
 *
 * This is a standard SE(2) transform applied on the XZ plane.
 *
 * Why yaw only
 * ------------
 * ARCore's +Y is gravity-aligned, which matches every sane building frame.
 * Pitch/roll differences between the two frames would mean one of them is
 * tilted relative to gravity — that's not a real building coordinate system.
 * Restricting to yaw also keeps calibration robust to the user holding the
 * phone at any angle during the "face the door" step.
 *
 * Thread safety
 * -------------
 * This class is immutable; the caller (CalibrationManager) holds a reference
 * that can be swapped atomically on recalibration.
 */
data class FrameAlignment(
    /** ARCore-frame X of the building origin (0,0,0). */
    val originX: Float,
    /**
     * ARCore-frame Y of the building origin (0,0,0).
     *
     * This is the crucial "where is the floor" offset. ARCore's Y=0 is
     * wherever the phone was at session start — usually chest or face height,
     * NOT the floor. Without this offset, every building point at y=0 ends
     * up projected ~1.5 m too high (floating in front of the user).
     *
     * We solve for this at calibration time: the user is standing at a known
     * node, holding the phone at approximately eye height. The camera's Y in
     * ARCore is that eye height. The building's floor level sits
     * `eyeHeightMeters` below that, adjusted for whichever floor the start
     * node lives on — see [fromCalibration].
     */
    val originY: Float,
    /** ARCore-frame Z of the building origin (0,0,0). */
    val originZ: Float,
    /** Yaw rotation (radians) from building +Z to ARCore +Z. */
    val yawRadians: Float,
) {

    private val cosYaw = cos(yawRadians.toDouble()).toFloat()
    private val sinYaw = sin(yawRadians.toDouble()).toFloat()

    /**
     * Converts a building-frame 3D point into ARCore world-frame coordinates.
     * Both frames are gravity-aligned so Y only needs a constant offset, but
     * that offset is NOT zero — see [originY].
     */
    fun buildingToArcore(bx: Float, by: Float, bz: Float): FloatArray {
        val ax = originX + cosYaw * bx + sinYaw * bz
        val ay = originY + by
        val az = originZ - sinYaw * bx + cosYaw * bz
        return floatArrayOf(ax, ay, az)
    }

    /**
     * Converts an ARCore world-frame 3D point back into building-frame
     * coordinates. Useful for debug UI and wrong-direction detection.
     */
    fun arcoreToBuilding(ax: Float, ay: Float, az: Float): FloatArray {
        val dx = ax - originX
        val dy = ay - originY
        val dz = az - originZ
        val bx = cosYaw * dx - sinYaw * dz
        val bz = sinYaw * dx + cosYaw * dz
        return floatArrayOf(bx, dy, bz)
    }

    /**
     * Converts an ARCore yaw (e.g. the device heading) into a building-frame
     * yaw. This is the key function for bearing calculations: once the
     * alignment is known, every relative bearing the app computes is in the
     * correct frame.
     */
    fun arcoreYawToBuildingYaw(arcoreYawRad: Float): Float {
        return arcoreYawRad - yawRadians
    }

    companion object {
        /**
         * Builds a transform that places the building origin at the given
         * ARCore pose, with the given ARCore yaw interpreted as "facing
         * building +Z" (i.e. straight down the building's reference axis).
         *
         * Typical usage from the calibration screen:
         *
         *   val pose = frame.camera.pose
         *   val camYaw = FrameAlignment.extractYawFromPose(
         *       pose.qx(), pose.qy(), pose.qz(), pose.qw()
         *   )
         *
         *   // The user is standing at building node (bx, by, bz) and was
         *   // told to face building +Z before tapping Confirm.
         *   val t = FrameAlignment.fromCalibration(
         *       buildingX = node.position.x,
         *       buildingY = node.position.y,
         *       buildingZ = node.position.z,
         *       arcoreCamX = pose.tx(),
         *       arcoreCamY = pose.ty(),
         *       arcoreCamZ = pose.tz(),
         *       arcoreCamYawRad = camYaw,
         *   )
         */
        fun fromCalibration(
            buildingX: Float,
            buildingY: Float,
            buildingZ: Float,
            arcoreCamX: Float,
            arcoreCamY: Float,
            arcoreCamZ: Float,
            arcoreCamYawRad: Float,
            eyeHeightMeters: Float = 1.5f,
        ): FrameAlignment {
            // The user's phone is pointing in building +Z direction right now,
            // so the ARCore yaw at this instant IS the building->ARCore yaw.
            val yaw = arcoreCamYawRad

            // --- XZ (horizontal) ---
            // The user is standing at (buildingX, _, buildingZ) in building frame.
            // Right now that same point is at (arcoreCamX, _, arcoreCamZ) in ARCore.
            // We need to find (originX, originZ) — the ARCore position of
            // building (0, _, 0). From the forward transform:
            //   arcoreCamX = originX + cos(yaw)*buildingX + sin(yaw)*buildingZ
            //   arcoreCamZ = originZ - sin(yaw)*buildingX + cos(yaw)*buildingZ
            val c = cos(yaw.toDouble()).toFloat()
            val s = sin(yaw.toDouble()).toFloat()
            val originX = arcoreCamX - c * buildingX - s * buildingZ
            val originZ = arcoreCamZ + s * buildingX - c * buildingZ

            // --- Y (vertical / floor plane) ---
            // The user's EYE is at ARCore Y = arcoreCamY. Their FEET are at
            // approximately `arcoreCamY - eyeHeightMeters` in the ARCore
            // frame (chest-high phone assumption). Their feet correspond to
            // building Y = `buildingY` (the floor they're actually on).
            //
            // We need originY such that:
            //     arcore_floor_of_start = originY + buildingY
            //     arcore_floor_of_start = arcoreCamY - eyeHeightMeters
            //
            // Solving:
            //     originY = arcoreCamY - eyeHeightMeters - buildingY
            //
            // With this, any waypoint at building Y = floorN*floorHeight
            // projects to ARCore Y = (camY - eye) + (floorN - startFloor)*h,
            // i.e. the same floor = on the ground, a floor up = one slab
            // higher, etc.
            val originY = arcoreCamY - eyeHeightMeters - buildingY

            return FrameAlignment(originX, originY, originZ, yaw)
        }

        /**
         * Extracts the yaw (heading around +Y) from an ARCore [com.google.ar.core.Pose].
         *
         * ARCore poses are quaternion rotations applied to the camera's local
         * frame, where the camera looks down its local -Z axis. We take the
         * forward vector (0,0,-1), rotate it by the pose, project onto the XZ
         * plane and compute atan2.
         *
         * The returned yaw follows ARCore's convention: 0 radians = facing
         * -Z (the direction the phone was pointing when the session started).
         * Positive yaw = rotating right (clockwise viewed from above).
         */
        fun extractYawFromPose(
            qx: Float, qy: Float, qz: Float, qw: Float,
        ): Float {
            // Rotate the forward vector (0,0,-1) by the quaternion (qx,qy,qz,qw).
            // The general rotation of vector v by quaternion q:
            //   v' = q * v * q⁻¹
            // For v = (0,0,-1) this simplifies to:
            //   fx = -2 * (qx*qz + qw*qy)
            //   fy = -2 * (qy*qz - qw*qx)
            //   fz = -(1 - 2*(qx*qx + qy*qy))
            val fx = -2f * (qx * qz + qw * qy)
            val fz = -(1f - 2f * (qx * qx + qy * qy))
            // atan2 of the XZ projection gives the heading around +Y.
            return atan2(fx, fz)
        }

        /** Normalizes a signed angle (radians) into the range [-pi, pi]. */
        fun normalizeRad(angle: Float): Float {
            var a = angle
            val twoPi = (2 * PI).toFloat()
            while (a > PI) a -= twoPi
            while (a < -PI) a += twoPi
            return a
        }

        /** Normalizes a signed angle (degrees) into the range [-180, 180]. */
        fun normalizeDeg(angle: Float): Float {
            var a = angle % 360f
            if (a > 180f) a -= 360f
            if (a < -180f) a += 360f
            return a
        }
    }
}
