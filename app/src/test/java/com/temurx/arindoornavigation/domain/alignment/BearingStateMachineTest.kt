package com.temurx.arindoornavigation.domain.alignment

import com.temurx.arindoornavigation.domain.alignment.BearingStateMachine.State
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit tests for the 4-state UI machine driving the AR navigation overlay.
 *
 * The machine is the single source of truth for which overlay variant
 * (full path / dimmed+chevron / big turn arrow / U-turn) is shown at any
 * moment, so correctness here directly determines whether the UI feels
 * responsive or janky in live demos.
 *
 * The machine has hysteresis and a 300 ms dwell timer — tests exercise both.
 */
class BearingStateMachineTest {

    private fun fsm() = BearingStateMachine()

    // ---------------------------------------------------------------------
    // Basic thresholds: each bearing band maps to the expected state after
    // the dwell timer expires.
    // ---------------------------------------------------------------------
    @Test
    fun `zero bearing is ON_TRACK`() {
        val m = fsm()
        val s = m.update(0f, 0L)
        assertEquals(State.ON_TRACK, s)
    }

    @Test
    fun `40 degree bearing is DRIFTING after dwell`() {
        val m = fsm()
        m.update(40f, 0L)           // request
        val s = m.update(40f, 500L) // dwell expired
        assertEquals(State.DRIFTING, s)
    }

    @Test
    fun `80 degree bearing is OFF_AXIS after dwell`() {
        val m = fsm()
        m.update(80f, 0L)
        val s = m.update(80f, 500L)
        assertEquals(State.OFF_AXIS, s)
    }

    @Test
    fun `170 degree bearing is WRONG_WAY after dwell`() {
        val m = fsm()
        m.update(170f, 0L)
        val s = m.update(170f, 500L)
        assertEquals(State.WRONG_WAY, s)
    }

    // ---------------------------------------------------------------------
    // Sign independence: -40° (target to the left) must drive the same
    // state as +40° (target to the right).
    // ---------------------------------------------------------------------
    @Test
    fun `negative bearings produce same state as positive ones`() {
        val left = fsm()
        val right = fsm()
        left.update(-70f, 0L); val sL = left.update(-70f, 500L)
        right.update(70f, 0L); val sR = right.update(70f, 500L)
        assertEquals(sL, sR)
        assertEquals(State.OFF_AXIS, sL)
    }

    // ---------------------------------------------------------------------
    // Signed bearing is preserved so the overlay can pick "Turn left" vs
    // "Turn right" even while the absolute state is the same.
    // ---------------------------------------------------------------------
    @Test
    fun `signed bearing is exposed for left vs right decisions`() {
        val m = fsm()
        m.update(-80f, 0L)
        assertEquals(-80f, m.signedBearingDeg)
        assertEquals(80f, m.relativeBearingDeg)
    }

    // ---------------------------------------------------------------------
    // Dwell timer: a single state request does NOT transition if less than
    // 300 ms has elapsed since the request.
    // ---------------------------------------------------------------------
    @Test
    fun `state transition is blocked until dwell timer expires`() {
        val m = fsm()
        m.update(0f, 0L)          // start ON_TRACK
        val s1 = m.update(80f, 100L)
        assertEquals(State.ON_TRACK, s1)
        val s2 = m.update(80f, 399L)
        assertEquals(State.ON_TRACK, s2)
        val s3 = m.update(80f, 400L)
        assertEquals(State.OFF_AXIS, s3)
    }

    // ---------------------------------------------------------------------
    // Hysteresis: leaving OFF_AXIS toward ON_TRACK requires crossing the
    // INNER threshold (~55° or less), not just dropping back under 65°.
    // This prevents flicker at the boundary.
    // ---------------------------------------------------------------------
    @Test
    fun `OFF_AXIS state does not drop back to DRIFTING at 60 degrees`() {
        val m = fsm()
        // Climb to OFF_AXIS
        m.update(80f, 0L); m.update(80f, 400L)
        assertEquals(State.OFF_AXIS, m.state)
        // Just below 65° enter threshold — still inside OFF_AXIS hysteresis
        val s = m.update(60f, 1000L)
        val s2 = m.update(60f, 1400L)
        // The exit threshold is at |bearing| < 55°, so 60° remains OFF_AXIS.
        assertEquals(State.OFF_AXIS, s)
        assertEquals(State.OFF_AXIS, s2)
    }

    @Test
    fun `OFF_AXIS state exits to DRIFTING once bearing drops under 55`() {
        val m = fsm()
        m.update(80f, 0L); m.update(80f, 400L)
        assertEquals(State.OFF_AXIS, m.state)
        m.update(40f, 1000L)
        val s = m.update(40f, 1400L)
        assertEquals(State.DRIFTING, s)
    }

    // ---------------------------------------------------------------------
    // WRONG_WAY only yields when the bearing drops below 120° (the exit
    // threshold). A 130° bearing while already in WRONG_WAY stays there.
    // ---------------------------------------------------------------------
    @Test
    fun `WRONG_WAY sticks until bearing drops below 120`() {
        val m = fsm()
        m.update(160f, 0L); m.update(160f, 500L)
        assertEquals(State.WRONG_WAY, m.state)
        m.update(125f, 1000L)
        val s = m.update(125f, 1500L)
        assertEquals(State.WRONG_WAY, s)
    }

    @Test
    fun `WRONG_WAY exits to OFF_AXIS below 120`() {
        val m = fsm()
        m.update(160f, 0L); m.update(160f, 500L)
        m.update(115f, 1000L)
        val s = m.update(115f, 1500L)
        assertEquals(State.OFF_AXIS, s)
    }

    // ---------------------------------------------------------------------
    // Reset wipes all internal state back to ON_TRACK — used after
    // re-calibration so the overlay does not carry stale bearings forward.
    // ---------------------------------------------------------------------
    @Test
    fun `reset returns to ON_TRACK and clears signed bearing`() {
        val m = fsm()
        m.update(160f, 0L); m.update(160f, 500L)
        assertEquals(State.WRONG_WAY, m.state)
        m.reset()
        assertEquals(State.ON_TRACK, m.state)
        assertEquals(0f, m.signedBearingDeg)
        assertEquals(0f, m.relativeBearingDeg)
    }
}
