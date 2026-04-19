package com.temurx.arindoornavigation.domain.alignment

import kotlin.math.abs

/**
 * Four-state UI machine driven by the absolute relative bearing between the
 * user's current heading and the bearing to the next waypoint (in the building
 * frame, i.e. AFTER the FrameAlignment transform has been applied).
 *
 * Thresholds and hysteresis are based on UX research from Baudisch Halo/Wedge
 * (CHI 2003/2008) and the Google Maps Live View walking-mode behavior — see
 * docs/research/03_ux_patterns.md for the source table.
 *
 * State ladder:
 *   ON_TRACK  (|bearing| < 25°)   — full path, "Go straight"
 *   DRIFTING  (25° - 60°)         — dimmed path + edge chevron
 *   OFF_AXIS  (60° - 135°)        — hide path, big 2D turn arrow
 *   WRONG_WAY (|bearing| > 135°)  — full-screen U-turn overlay
 *
 * Hysteresis: transitions use separate enter/exit thresholds so the UI does
 * not flicker when the user's bearing oscillates around a boundary. Every
 * state change is also gated by a 300 ms dwell timer.
 */
class BearingStateMachine {

    enum class State {
        ON_TRACK,
        DRIFTING,
        OFF_AXIS,
        WRONG_WAY,
    }

    /** Current state. Reads are safe from any thread (single volatile). */
    @Volatile
    var state: State = State.ON_TRACK
        private set

    /** Most recent relative bearing in degrees, normalized to [-180, 180]. */
    @Volatile
    var relativeBearingDeg: Float = 0f
        private set

    /** Signed bearing — positive = target is to the right, negative = left. */
    @Volatile
    var signedBearingDeg: Float = 0f
        private set

    private var pendingState: State = State.ON_TRACK
    private var pendingSinceMs: Long = 0L
    private val dwellMs: Long = 300L

    /**
     * Feeds a new relative bearing measurement and advances the state machine.
     * Returns the (possibly unchanged) current state after debouncing.
     *
     * @param signedBearing The relative bearing in degrees, where 0 = target
     *   is directly ahead, positive = target is to the right, and the value
     *   is already normalized into [-180, 180].
     * @param nowMs The current monotonic time in milliseconds. Pass in
     *   `System.currentTimeMillis()` from the caller.
     */
    fun update(signedBearing: Float, nowMs: Long): State {
        signedBearingDeg = signedBearing
        val abs = abs(signedBearing)
        relativeBearingDeg = abs

        // Enter / exit thresholds with hysteresis. Entering a more-severe
        // state is easier than leaving it — this matches how drivers experience
        // turn-by-turn instructions and prevents flicker at the edges.
        val target = when (state) {
            State.ON_TRACK -> {
                when {
                    abs >= 145f -> State.WRONG_WAY
                    abs >= 65f  -> State.OFF_AXIS
                    abs >= 30f  -> State.DRIFTING
                    else        -> State.ON_TRACK
                }
            }
            State.DRIFTING -> {
                when {
                    abs >= 145f -> State.WRONG_WAY
                    abs >= 65f  -> State.OFF_AXIS
                    abs < 20f   -> State.ON_TRACK
                    else        -> State.DRIFTING
                }
            }
            State.OFF_AXIS -> {
                when {
                    abs >= 145f -> State.WRONG_WAY
                    abs < 55f   -> State.DRIFTING
                    else        -> State.OFF_AXIS
                }
            }
            State.WRONG_WAY -> {
                when {
                    abs < 120f -> State.OFF_AXIS
                    else       -> State.WRONG_WAY
                }
            }
        }

        if (target != pendingState) {
            pendingState = target
            pendingSinceMs = nowMs
        }

        if (target != state && nowMs - pendingSinceMs >= dwellMs) {
            state = target
        }

        return state
    }

    /** Resets the machine to ON_TRACK — useful after a re-calibration. */
    fun reset() {
        state = State.ON_TRACK
        pendingState = State.ON_TRACK
        pendingSinceMs = 0L
        relativeBearingDeg = 0f
        signedBearingDeg = 0f
    }
}
