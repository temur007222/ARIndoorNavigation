# AR Navigation UX Patterns: Off-Screen Waypoints & Wrong-Direction Feedback

## Executive Summary

AR-wayfinding HCI literature and commercial AR nav apps converge on a layered feedback model: (1) keep the target pointer alive when the waypoint leaves the frustum via an edge chevron or Wedge-style indicator, (2) detect misalignment with two independent signals (relative bearing + distance-trend), and (3) escalate guidance progressively — passive chevron → directional pulse → full-screen "turn around" overlay. Google Maps Live View validates this pattern at scale.

## 1. Off-Screen Waypoint Indicators

**Academic foundation.** Baudisch & Rosenholtz's **Halo** (CHI 2003) and Gustafson & Baudisch's **Wedge** (CHI 2008) are the canonical off-screen target techniques. In Gustafson's experiment Wedge beat Halo in error rate, and Halo beat arrow-based indicators by 16-33% in task completion.

For a single-target AR nav app (one active waypoint at a time), an **edge chevron is sufficient and simpler than Wedge**.

**Commercial patterns.**
- **Google Maps Live View** uses three layered affordances: giant world-anchored 3D arrows on the ground, a floating "X m ahead" badge, and a red pin at the destination. When the target leaves the camera frustum, Live View fades the ground arrows and shows a 2D overlay chevron + "Look this way" copy.
- Live View blanks the screen if the phone drops from "up" posture — a forcing function you should replicate.

**Recommendation for your app.** Implement a **screen-edge chevron** that:
- Lives on a 2D HUD layer (not a world-anchored ARCore node — avoids drift).
- Computes its angle from `relativeBearing = targetBearing - cameraYaw` normalized to [-180°, 180°].
- Sits on an ellipse inset 48 dp from the screen edge, rotated to point at the off-screen target.
- Fades in over 150 ms when `|relativeBearing| > 25°` AND the waypoint's projected screen position falls outside the viewport.

## 2. "Turn Around" Detection & Prompts

**Three-tier bearing ladder (recommended).** Build your UI on three bands of `|relativeBearing|`:

| `|bearing_rel|` | State | What to show |
|---|---|---|
| 0°-25° | **on-track** | Full AR path, "Go straight — X m" |
| 25°-60° | **drifting** | Keep path at 40% opacity, edge chevron pulsing at 1 Hz |
| 60°-135° | **off-axis** | Hide world path, large 2D rotating arrow, "Turn [left/right]", single haptic |
| 135°-180° | **wrong way** | Full-screen 60% overlay + U-turn glyph + "Turn around", double haptic |

**Hysteresis is critical:** require `|bearing| > 140°` to enter the "turn around" state and `< 120°` to exit, so the overlay does not flicker. Debounce all transitions with a **300 ms dwell timer**.

## 3. Wrong-Direction (Distance-Trend) Detection

ARCore's pose is smooth but suffers cumulative drift on the order of **1-3% of distance travelled** in typical indoor conditions.

**Recommended detection loop:**
- Sample `distanceToNextWaypoint` at **2 Hz** (every 500 ms).
- Maintain a rolling window of the last **10 samples (5 s)**.
- Compute slope via least-squares linear fit; flag "wrong direction" if `slope > +0.3 m/s` sustained for ≥ **3 s**.
- Tolerance band: ignore changes where `|Δdistance| < 0.5 m` within a 2 s window — absorbs ARCore pose jitter and natural gait sway.
- Require the user to actually be moving (`walkingSpeed > 0.4 m/s` via step detector) before triggering.
- Correction prompt: a non-blocking toast at the bottom — "You're heading away from your destination" — plus reroute the path line.

## 4. AR Path Rendering Visual Clarity

**Width.** Google Maps Live View's world-anchored arrows are roughly **1.2-1.5 m wide**. For an indoor app, render the path as a ribbon **0.4-0.6 m wide**.

**Color.** Live View uses **blue (#1A73E8)** for the route line and chevrons, and **red (#EA4335)** for the destination pin. Add a **2-4 dp white outer stroke** for contrast. Reserve red for error/turn-around states.

**Look-ahead distance.** Render path geometry only for the next **8-12 m**. Fade the far end over the last 2 m using a gradient alpha.

**World-anchored vs screen-space.** Use world-anchored geometry for **the path itself and the next-waypoint marker**. Use screen-space 2D for **chevrons, distance badges, instruction text, and the turn-around overlay**.

## 5. Accessibility & Readability

The multivocal AR-text-readability review (Springer, 2024) recommends a **contrast ratio ≥ 7:1** (WCAG AAA) for video-see-through AR. Practical rules:
- Render text on a **pill-shaped background chip** (#000000 @ 70% alpha, 16 dp corner radius, 12 dp padding).
- Minimum text size **16 sp** for body, **20 sp** for primary instruction, **28 sp** for the turn-around prompt.
- Haptic fallback for every critical visual event.

## Decision Matrix

| `|bearing_rel|` | Distance trend | Pattern shown | World geom | Haptic |
|---|---|---|---|---|
| 0°-25° | decreasing | Full AR path + "Go straight X m" chip | on | none |
| 0°-25° | increasing ≥3 s | Full path + bottom toast "Heading away" | on | single tap |
| 25°-60° | any | Dimmed path + edge chevron (pulsing 1 Hz) | 40% | none |
| 60°-135° | any | Hide path; large 2D rotating arrow + "Turn left/right" | off | single 40 ms |
| 135°-180° | any | Full-screen 60% overlay + U-turn glyph + "Turn around" | off | double tap 400 ms apart |
| any | device not "up" | Blank overlay "Raise your phone" (Live View pattern) | off | none |

Hysteresis: enter turn-around at 140°, exit at 120°. Transition dwell 300 ms. Distance-trend slope threshold 0.3 m/s over 5 s window sampled at 2 Hz.

## Key Takeaways for Implementation

1. **Two independent detectors** (bearing + distance trend) with **different UI escalations** — bearing drives modal overlays, distance drives non-modal toasts.
2. **2D screen-space HUD for feedback, 3D world-anchored for the path itself.** ARCore drift breaks world-anchored chevrons within a minute of walking.
3. **Hysteresis + dwell timers everywhere.** AR pose noise + natural head motion will flicker any naive threshold system.
4. **Pill-chip text backgrounds for 7:1 contrast.**
5. **Copy Live View's "phone down" forcing function** — blank the screen when the device is not raised.

## Sources

- Baudisch & Rosenholtz — Halo (CHI 2003)
- Gustafson & Baudisch — Wedge (CHI 2008)
- Text readability in AR — Springer 2024 (7:1 for video-see-through)
- Google — "A new sense of direction with Live View" blog
- Walking Straight ICAD paper (7.5°-15° thresholds)
- Smartphone-Based Pedestrian Dead Reckoning (PMC, sampling rates)
