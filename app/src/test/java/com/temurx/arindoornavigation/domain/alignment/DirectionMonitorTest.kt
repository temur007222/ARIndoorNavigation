package com.temurx.arindoornavigation.domain.alignment

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for the linear-regression based wrong-direction detector.
 *
 * Covers:
 *   - steady approach never fires
 *   - steady retreat fires after the sustained-ms threshold
 *   - brief drift followed by recovery does NOT fire
 *   - reset clears history
 */
class DirectionMonitorTest {

    private fun monitor() = DirectionMonitor(
        windowSize = 10,
        wrongWaySlopeThreshold = 0.3f,
        sustainedMs = 3000L,
    )

    // ---------------------------------------------------------------------
    // Walking toward the waypoint: distance decreases, detector stays cold.
    // ---------------------------------------------------------------------
    @Test
    fun `walking toward the waypoint never fires`() {
        val m = monitor()
        var d = 20f
        for (i in 0..20) {
            val fired = m.update(d, (i * 500L))
            assertFalse("Unexpected fire at iteration $i (d=$d)", fired)
            d -= 0.5f
        }
    }

    // ---------------------------------------------------------------------
    // Walking AWAY at ~1 m/s: should fire after enough sustained samples.
    // ---------------------------------------------------------------------
    @Test
    fun `walking away fires after sustained window`() {
        val m = monitor()
        var d = 5f
        var lastFired = false
        // Sample at 2 Hz for 10 seconds
        for (i in 0..20) {
            lastFired = m.update(d, (i * 500L))
            d += 0.5f // + 1 m/s — well above 0.3 m/s threshold
        }
        assertTrue("Detector should have fired after 10 s of retreat", lastFired)
    }

    // ---------------------------------------------------------------------
    // Brief drift followed by recovery does NOT fire — the least-squares
    // slope stays below threshold once the user walks back.
    // ---------------------------------------------------------------------
    @Test
    fun `brief drift and recovery does not fire`() {
        val m = monitor()
        var firedEver = false
        // Start approaching
        var d = 10f
        var t = 0L
        for (i in 0..5) {
            firedEver = firedEver || m.update(d, t)
            d -= 0.5f
            t += 500L
        }
        // Drift away for 1 second (2 samples)
        for (i in 0..1) {
            firedEver = firedEver || m.update(d, t)
            d += 0.5f
            t += 500L
        }
        // Back to approaching
        for (i in 0..10) {
            firedEver = firedEver || m.update(d, t)
            d -= 0.5f
            t += 500L
        }
        assertFalse("Brief drift should not fire the detector", firedEver)
    }

    // ---------------------------------------------------------------------
    // Reset clears the sample history — a subsequent steady approach must
    // not fire even if the prior state was about to trip.
    // ---------------------------------------------------------------------
    @Test
    fun `reset clears pending wrong-way state`() {
        val m = monitor()
        var d = 5f
        var t = 0L
        repeat(5) {
            m.update(d, t); d += 0.5f; t += 500L
        }
        m.reset()
        var fired = false
        var d2 = 10f
        var t2 = 0L
        repeat(10) {
            fired = fired || m.update(d2, t2)
            d2 -= 0.3f
            t2 += 500L
        }
        assertFalse(fired)
    }
}
