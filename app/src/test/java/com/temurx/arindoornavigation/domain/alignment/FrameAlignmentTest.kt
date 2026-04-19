package com.temurx.arindoornavigation.domain.alignment

import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Unit tests for [FrameAlignment].
 *
 * These tests cover the thesis claim: "given one known correspondence between
 * a building-frame node and an ARCore camera pose at calibration time, the
 * system computes a rigid SE(2) transform (+ Y offset for floor plane) that
 * correctly maps every subsequent waypoint into ARCore world space and every
 * ARCore pose back into the building frame."
 *
 * Each test states the invariant in plain English and exercises it with
 * deterministic poses so the results can be cross-checked by hand.
 */
class FrameAlignmentTest {

    private val eps = 0.001f
    private val eyeH = 1.5f

    // ---------------------------------------------------------------------
    // Identity calibration: user is standing at building origin, facing +Z,
    // with the phone at the same spot in ARCore.
    // ---------------------------------------------------------------------
    @Test
    fun `identity calibration puts building origin at ARCore camera position`() {
        val align = FrameAlignment.fromCalibration(
            buildingX = 0f, buildingY = 0f, buildingZ = 0f,
            arcoreCamX = 0f, arcoreCamY = 1.5f, arcoreCamZ = 0f,
            arcoreCamYawRad = 0f,
            eyeHeightMeters = eyeH,
        )
        assertEquals(0f, align.originX, eps)
        assertEquals(0f, align.originZ, eps)
        // Floor is 1.5 m below the phone.
        assertEquals(0f, align.originY, eps)
        assertEquals(0f, align.yawRadians, eps)
    }

    // ---------------------------------------------------------------------
    // Round-trip test: building → arcore → building should be the identity
    // for any yaw + translation + eye-height.
    // ---------------------------------------------------------------------
    @Test
    fun `building to arcore and back recovers the original point`() {
        val align = FrameAlignment.fromCalibration(
            buildingX = 5f, buildingY = 0f, buildingZ = 3f,
            arcoreCamX = 2f, arcoreCamY = 1.55f, arcoreCamZ = -4f,
            arcoreCamYawRad = (PI / 4).toFloat(),
            eyeHeightMeters = eyeH,
        )
        val origBx = 12.3f
        val origBy = 2.2f
        val origBz = -7.8f
        val arc = align.buildingToArcore(origBx, origBy, origBz)
        val back = align.arcoreToBuilding(arc[0], arc[1], arc[2])
        assertEquals(origBx, back[0], eps)
        assertEquals(origBy, back[1], eps)
        assertEquals(origBz, back[2], eps)
    }

    // ---------------------------------------------------------------------
    // The user's calibration node must map exactly onto the camera's horizontal
    // position (ARCore XZ), because that's the correspondence we're using.
    // ---------------------------------------------------------------------
    @Test
    fun `calibration node maps to camera XZ after transform`() {
        val bx = 10f; val by = 0f; val bz = 5f
        val camX = -3f; val camY = 1.5f; val camZ = 12f
        val yaw = 0.6f

        val align = FrameAlignment.fromCalibration(
            buildingX = bx, buildingY = by, buildingZ = bz,
            arcoreCamX = camX, arcoreCamY = camY, arcoreCamZ = camZ,
            arcoreCamYawRad = yaw,
        )
        val a = align.buildingToArcore(bx, by, bz)
        assertEquals(camX, a[0], eps)
        assertEquals(camZ, a[2], eps)
        // Y of the calibration node should be (cam Y - eye height) i.e. the
        // physical floor level at the calibration spot.
        assertEquals(camY - eyeH, a[1], eps)
    }

    // ---------------------------------------------------------------------
    // Floor-plane correctness: a waypoint at building Y=0 on the same floor
    // as the calibration node must project to ARCore Y = camY - eyeHeight,
    // regardless of where it sits horizontally. (This is the "path glued to
    // the floor" invariant.)
    // ---------------------------------------------------------------------
    @Test
    fun `waypoint at building Y 0 on same floor projects to ARCore floor Y`() {
        val align = FrameAlignment.fromCalibration(
            buildingX = 4f, buildingY = 0f, buildingZ = 8f,
            arcoreCamX = 1.2f, arcoreCamY = 1.5f, arcoreCamZ = -0.3f,
            arcoreCamYawRad = 1.1f,
        )
        val a = align.buildingToArcore(20f, 0f, -5f)
        assertEquals(1.5f - eyeH, a[1], eps)  // == 0f
    }

    // ---------------------------------------------------------------------
    // Multi-floor correctness: a waypoint 4 m above the start node (i.e.
    // one floor up in our building JSON) must project 4 m above the
    // physical floor.
    // ---------------------------------------------------------------------
    @Test
    fun `floor plus one waypoint projects 4 metres above calibration floor`() {
        val align = FrameAlignment.fromCalibration(
            buildingX = 0f, buildingY = 0f, buildingZ = 0f,
            arcoreCamX = 0f, arcoreCamY = 1.6f, arcoreCamZ = 0f,
            arcoreCamYawRad = 0f,
            eyeHeightMeters = 1.6f,
        )
        val a = align.buildingToArcore(5f, 4f, 0f)
        // Floor is at camY - eye = 0. Floor+1 is 4 m above. ARCore Y == 4.
        assertEquals(4f, a[1], eps)
    }

    // ---------------------------------------------------------------------
    // Calibrating while standing on floor 2 (building Y=8) puts the physical
    // floor of the calibration spot AT 1.5 m below the camera, and floor 0
    // of the building (Y=0) 8 m below that.
    // ---------------------------------------------------------------------
    @Test
    fun `calibration on upper floor shifts origin downward for lower floors`() {
        val align = FrameAlignment.fromCalibration(
            buildingX = 0f, buildingY = 8f, buildingZ = 0f,
            arcoreCamX = 0f, arcoreCamY = 1.5f, arcoreCamZ = 0f,
            arcoreCamYawRad = 0f,
        )
        val floorOfStart = align.buildingToArcore(0f, 8f, 0f)
        val floorZero = align.buildingToArcore(0f, 0f, 0f)
        assertEquals(0f, floorOfStart[1], eps)   // cam Y - eye = 0
        assertEquals(-8f, floorZero[1], eps)     // 8 m below calibration floor
    }

    // ---------------------------------------------------------------------
    // Yaw correctness: rotating the phone 90° clockwise (to building +X)
    // after calibrating with camera facing building +Z should report a
    // building yaw of +90°.
    // ---------------------------------------------------------------------
    @Test
    fun `ninety degree phone rotation maps to ninety degree building yaw`() {
        val calibrationYaw = 0.3f // arbitrary arcore yaw at calibration
        val align = FrameAlignment.fromCalibration(
            buildingX = 0f, buildingY = 0f, buildingZ = 0f,
            arcoreCamX = 0f, arcoreCamY = 1.5f, arcoreCamZ = 0f,
            arcoreCamYawRad = calibrationYaw,
        )
        // User rotates 90° clockwise — their new ARCore yaw is cal + pi/2.
        val newArcoreYaw = calibrationYaw + (PI / 2).toFloat()
        val bldgYaw = align.arcoreYawToBuildingYaw(newArcoreYaw)
        assertEquals((PI / 2).toFloat(), bldgYaw, eps)
    }

    // ---------------------------------------------------------------------
    // Yaw extractor: identity quaternion (0,0,0,1) means the camera is
    // looking down -Z (ARCore default). Our yaw extractor computes
    // `atan2(fx, fz)` on the world-space forward vector (0, 0, -1), which
    // gives ±π — the two values are equivalent modulo 2π.
    // ---------------------------------------------------------------------
    @Test
    fun `extractYawFromPose returns pi for identity quaternion`() {
        val yaw = FrameAlignment.extractYawFromPose(0f, 0f, 0f, 1f)
        assertEquals(PI.toFloat(), kotlin.math.abs(yaw), eps)
    }

    // ---------------------------------------------------------------------
    // Yaw extractor on a pure +Y rotation of 90° (qy = sin(45°), qw = cos(45°)).
    // Forward vector rotates from (0,0,-1) to (-1,0,0), atan2(-1, 0) = -pi/2,
    // so yaw = -pi/2.
    // ---------------------------------------------------------------------
    @Test
    fun `extractYawFromPose on ninety degree Y rotation returns minus pi over two`() {
        val s = sin(PI.toFloat() / 4)
        val c = cos(PI.toFloat() / 4)
        val yaw = FrameAlignment.extractYawFromPose(0f, s, 0f, c)
        assertEquals(-(PI / 2).toFloat(), yaw, eps)
    }

    // ---------------------------------------------------------------------
    // normalizeDeg / normalizeRad wrap around correctly.
    // ---------------------------------------------------------------------
    @Test
    fun `normalizeDeg wraps values into minus 180 to 180`() {
        assertEquals(10f, FrameAlignment.normalizeDeg(370f), eps)
        assertEquals(-170f, FrameAlignment.normalizeDeg(190f), eps)
        assertEquals(180f, FrameAlignment.normalizeDeg(180f), eps)
        assertEquals(-180f, FrameAlignment.normalizeDeg(-180f), eps)
        assertEquals(0f, FrameAlignment.normalizeDeg(0f), eps)
    }

    @Test
    fun `normalizeRad wraps values into minus pi to pi`() {
        val twoPi = (2 * PI).toFloat()
        assertEquals(0.1f, FrameAlignment.normalizeRad(0.1f + twoPi), eps)
        assertEquals(-0.2f, FrameAlignment.normalizeRad(-0.2f - twoPi), eps)
    }
}
