package com.temurx.arindoornavigation.domain.alignment

/**
 * Detects "user is walking away from the next waypoint" by fitting a linear
 * slope over a rolling window of (time, distance) samples.
 *
 * Design parameters from docs/research/03_ux_patterns.md:
 *   - Sample rate: ~2 Hz (the caller throttles, not this class)
 *   - Window: last 10 samples (5 s)
 *   - Wrong-way threshold: slope > +0.3 m/s sustained for >= 3 s
 *   - Tolerance band: jitter under 0.5 m within a 2 s window is ignored via
 *     the linear fit (short noise averages out)
 *
 * The monitor is pure Kotlin with no Android or ARCore dependencies so it can
 * be unit-tested directly.
 */
class DirectionMonitor(
    private val windowSize: Int = 10,
    /** Slope (m/s) above which the user is considered to be walking away. */
    private val wrongWaySlopeThreshold: Float = 0.3f,
    /** Minimum time the slope must stay above threshold before firing (ms). */
    private val sustainedMs: Long = 3000L,
) {

    private data class Sample(val timeMs: Long, val distance: Float)

    private val samples = ArrayDeque<Sample>()
    private var wrongWaySinceMs: Long = -1L

    /**
     * Records a new distance sample.
     *
     * @return `true` if the user has been drifting away long enough to warrant
     *   a prompt. Transitions from `false` → `true` only once per wrong-way
     *   episode; the caller should debounce UI notifications themselves.
     */
    fun update(distance: Float, nowMs: Long): Boolean {
        samples.addLast(Sample(nowMs, distance))
        while (samples.size > windowSize) samples.removeFirst()

        if (samples.size < 4) return false

        val slope = leastSquaresSlope()
        return if (slope > wrongWaySlopeThreshold) {
            if (wrongWaySinceMs < 0) wrongWaySinceMs = nowMs
            (nowMs - wrongWaySinceMs) >= sustainedMs
        } else {
            wrongWaySinceMs = -1L
            false
        }
    }

    /** Resets all history. Call on recalibration or when the route changes. */
    fun reset() {
        samples.clear()
        wrongWaySinceMs = -1L
    }

    /**
     * Simple least-squares slope of distance-vs-time over the current window.
     * Returns meters-per-second; positive = moving away from the waypoint.
     *
     * Formula:
     *   slope = (n*Σ(t*d) - Σt*Σd) / (n*Σ(t²) - (Σt)²)
     *
     * Uses time offsets from the first sample in seconds to keep numerical
     * conditioning reasonable (raw epoch milliseconds are too large).
     */
    private fun leastSquaresSlope(): Float {
        val n = samples.size
        if (n < 2) return 0f
        val t0 = samples.first().timeMs
        var sumT = 0.0
        var sumD = 0.0
        var sumTT = 0.0
        var sumTD = 0.0
        for (s in samples) {
            val t = (s.timeMs - t0) / 1000.0
            val d = s.distance.toDouble()
            sumT += t
            sumD += d
            sumTT += t * t
            sumTD += t * d
        }
        val denom = n * sumTT - sumT * sumT
        if (denom == 0.0) return 0f
        val slope = (n * sumTD - sumT * sumD) / denom
        return slope.toFloat()
    }
}
