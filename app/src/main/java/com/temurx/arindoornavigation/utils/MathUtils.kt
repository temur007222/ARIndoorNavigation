package com.temurx.arindoornavigation.utils

import kotlin.math.sqrt

object MathUtils {

    /**
     * Calculate Euclidean distance between two 3D points
     */
    fun distance3D(x1: Float, y1: Float, z1: Float, x2: Float, y2: Float, z2: Float): Float {
        val dx = x2 - x1
        val dy = y2 - y1
        val dz = z2 - z1
        return sqrt(dx * dx + dy * dy + dz * dz)
    }

    /**
     * Calculate 2D distance (ignore Y axis)
     */
    fun distance2D(x1: Float, z1: Float, x2: Float, z2: Float): Float {
        val dx = x2 - x1
        val dz = z2 - z1
        return sqrt(dx * dx + dz * dz)
    }

    /**
     * Linear interpolation
     */
    fun lerp(start: Float, end: Float, fraction: Float): Float {
        return start + (end - start) * fraction
    }

    /**
     * Clamp value between min and max
     */
    fun clamp(value: Float, min: Float, max: Float): Float {
        return when {
            value < min -> min
            value > max -> max
            else -> value
        }
    }

    /**
     * Convert degrees to radians
     */
    fun degreesToRadians(degrees: Float): Float {
        return degrees * Math.PI.toFloat() / 180f
    }

    /**
     * Convert radians to degrees
     */
    fun radiansToDegrees(radians: Float): Float {
        return radians * 180f / Math.PI.toFloat()
    }
}