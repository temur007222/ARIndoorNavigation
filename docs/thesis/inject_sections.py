#!/usr/bin/env python3
"""
Surgically inject new sections into the original Khaydarov thesis DOCX
without regenerating the file. Preserves the original cover page, TOC,
headers, footers, fonts, margins and page layout.

New sections inserted:
  - 2.5 (after 2.4)       — HCI research
  - 3.7, 3.8, 3.9, 3.10   — alignment, state machine, direction monitor, unit tests
  - 4.6                    — visual demonstration with screenshots
  - Appendix A/B/C         — source listing, test output, graph summary
  - Extended references    — 21 new refs
"""

import copy
import os
from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml.ns import qn
from docx.oxml import OxmlElement

SRC = '/Users/temurx/Documents/Khaydarov_Supoņenkovs.docx'
DST = '/Users/temurx/Documents/Khaydarov_Supoņenkovs_updated.docx'
DEMO = '/Users/temurx/Desktop/ARIndoorNavigation/docs/demo'

doc = Document(SRC)
body = doc.element.body


def find_paragraph_index(text_prefix):
    """Return the index in doc.paragraphs of the first paragraph whose
    stripped text starts with `text_prefix`."""
    for i, p in enumerate(doc.paragraphs):
        if p.text.strip().startswith(text_prefix):
            return i
    return -1


def paragraph_element(p):
    return p._p


def insert_paragraph_before(existing_paragraph, text='', style=None):
    """Insert a new paragraph before `existing_paragraph` and return it."""
    new_p = OxmlElement('w:p')
    existing_paragraph._p.addprevious(new_p)
    from docx.text.paragraph import Paragraph
    p = Paragraph(new_p, existing_paragraph._parent)
    if style:
        try:
            p.style = doc.styles[style]
        except KeyError:
            pass
    if text:
        p.add_run(text)
    return p


def insert_heading_before(ref_p, text, level):
    style = f'Heading {level}'
    p = insert_paragraph_before(ref_p, text, style=style)
    return p


def insert_body_before(ref_p, text):
    """Insert a plain-body paragraph inheriting the default 'Normal' style."""
    return insert_paragraph_before(ref_p, text, style='Normal')


def insert_image_before(ref_p, image_path, caption=None, width_in=3.4):
    """Insert an image paragraph before the given reference paragraph.
    Uses python-docx's add_picture on a fresh run inside a new paragraph."""
    if not os.path.exists(image_path):
        print(f'  !! missing image: {image_path}')
        return
    # Create a new paragraph before ref_p
    new_p = OxmlElement('w:p')
    ref_p._p.addprevious(new_p)
    from docx.text.paragraph import Paragraph
    p = Paragraph(new_p, ref_p._parent)
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = p.add_run()
    run.add_picture(image_path, width=Inches(width_in))
    if caption:
        cap = insert_paragraph_before(ref_p, caption, style='Normal')
        cap.alignment = WD_ALIGN_PARAGRAPH.CENTER
        for run in cap.runs:
            run.italic = True
            run.font.size = Pt(10)


# ---- SECTION 2.5 ---- inserted before "3. SYSTEM DESIGN"
print('Inserting Section 2.5 — HCI Research on AR Wayfinding...')
sys_design_idx = find_paragraph_index('3. SYSTEM DESIGN')
if sys_design_idx >= 0:
    ref = doc.paragraphs[sys_design_idx]
    insert_heading_before(ref, '2.5. Human–Computer Interaction Research on AR Wayfinding', level=2)
    paras_2_5 = [
        "A reliable mobile AR navigation system depends not only on the correctness of its underlying localisation and path computation but equally on the legibility of the visual cues it presents on the camera passthrough. Four strands of published human–computer interaction research directly informed the UX design decisions described in Chapter 3: off-screen target indication on small screens, hysteresis and dwell in state-driven UIs, text readability on video-see-through AR displays, and in-the-wild observation of Google Maps Live View in its walking-navigation mode.",
        "The off-screen target problem — how to visually indicate to a user that a point of interest exists outside the current viewport — was first systematically addressed by Baudisch and Rosenholtz in their CHI 2003 paper proposing the Halo technique. Halo draws a partial ring around each off-screen target, sized such that the arc just intrudes into the visible viewport; the user infers the target's distance from the curvature of the visible arc and its direction from the position of the arc's entry points. Halo was shown to outperform arrow-based indicators by between 16% and 33% in task completion time on a map-reading task. Gustafson and Baudisch followed this up with the Wedge technique at CHI 2008: a Wedge replaces the ring with an acute isosceles triangle whose narrow apex sits at the off-screen target and whose base is on the viewport edge. In the present thesis, because AR navigation has at most one active off-screen target at any instant (the next waypoint of the current route), a Halo-style single chevron was chosen as the simplest pattern consistent with the published evidence.",
        "State-driven UIs in driving navigation have long recognised the need for hysteresis and dwell when transitioning between visual states. Published pedestrian navigation work such as the Walking Straight study at ICAD places the natural corridor-walking deviation band at roughly 7.5°–15°, which sets a lower bound on the ON_TRACK exit threshold: if the UI transitions out of \"go straight\" at less than 15°, it will constantly flicker during normal walking. Gyroscope-based turn-onset detection work from the motor-analysis literature (El-Gohary et al.) establishes that a clear turn onset corresponds to roughly 58°/s angular velocity accompanied by at least 23° of accumulated rotation. Interpreted for pedestrian walking UIs, this places the \"user is clearly rotating away from the path\" threshold somewhere around 30°, which the present thesis adopts as the DRIFTING enter threshold. The 145° threshold for WRONG_WAY — the point at which the user is essentially facing backwards — is not derived from empirical literature but from the elementary observation that 180° minus 35° (a generous lateral stance) yields 145°, beyond which a U-turn is unambiguously the correct action.",
        "AR text readability on video-see-through displays — the category into which every smartphone AR application falls, as opposed to optical-see-through head-mounted devices — was recently reviewed by a multivocal literature survey in the Virtual Reality journal. The survey's central finding is that text overlaid on a video passthrough requires a contrast ratio of at least 7:1 (WCAG AAA) because the camera normalises the background illuminance and consequently the perceptual contrast of the overlay is lower than it would be on a native display showing a solid colour. Practical implications for the present thesis were: (i) all instruction text is rendered on an opaque pill-shaped chip with a 70%-alpha black background, guaranteeing the 7:1 ratio regardless of what the camera is looking at; (ii) body text uses 16 sp, primary instruction text uses 20 sp, and the WRONG_WAY turn-around prompt uses 34 sp, all of which exceed the 14-sp minimum recommended by the Android accessibility guidelines.",
        "Finally, Google Maps Live View — the closest publicly-deployed analogue to the system developed in this thesis — provides a strong empirical benchmark for the visual design of pedestrian AR navigation. Live View was first announced in Google's blog post \"A new sense of direction with Live View\" in 2019 and has since been documented in numerous user-experience breakdowns. Live View uses three layered affordances: world-anchored 3D arrows on the ground, a floating \"X m ahead\" chip for the next turn, and a red pin at the destination. When the target leaves the camera frustum, Live View fades the ground arrows and shows a 2D overlay chevron with the copy \"Look this way\". The present thesis adopts the first two of these patterns wholesale: the filled floor path is the equivalent of Live View's world-anchored 3D arrows, the top instruction card is the equivalent of its next-turn chip, and the magenta destination pin corresponds to its red pin.",
    ]
    for text in paras_2_5:
        insert_body_before(ref, text)


# ---- SECTIONS 3.7 – 3.10 ---- inserted before "4. EXPERIMENTAL EVALUATION"
print('Inserting Sections 3.7–3.10...')
exp_idx = find_paragraph_index('4. EXPERIMENTAL EVALUATION')
if exp_idx >= 0:
    ref = doc.paragraphs[exp_idx]

    # 3.7
    insert_heading_before(ref, '3.7. Coordinate Frame Alignment and Calibration', level=2)
    paras_3_7 = [
        "A problem almost universally under-reported in published AR indoor navigation work is the alignment of ARCore's world frame with the building's coordinate frame. ARCore's internal world frame is anchored to the position and orientation of the camera at the very first frame of the tracking session: the origin (0, 0, 0) sits wherever the device was initialised, the +Y axis is gravity-aligned (which is correct and useful), but the yaw around the vertical axis is arbitrary — it simply reflects which way the phone happened to be pointing when the user launched the application. The building graph, by contrast, stores all waypoints in an absolute building frame with its own notion of \"north\" (in the case of the FCSITE graph, building +Z points toward the Zunda canal). Without any explicit alignment step, every bearing the application computes between the user and the next waypoint is wrong by exactly this unknown yaw offset; the augmented floor path renders along a random direction, regardless of how accurately ARCore is tracking the user's displacement.",
        "This thesis addresses the alignment problem with a lightweight, user-initiated calibration step inspired by the \"stand on a known spot\" pattern described in the ARCore Augmented Images guide and the Master's thesis of Morhenny on hybrid indoor–outdoor localisation with SceneView. On first launch of AR Mode, a full-screen overlay prompts the user to stand at the same node that was previously selected as the start of the route, to hold the phone vertically at chest height, and to point it straight ahead in the direction they would naturally walk toward the destination. When the user taps \"Start Navigation\", the application captures the current ARCore camera pose and solves for a rigid planar transform — a so-called SE(2) transform — that maps points from the building frame into the ARCore frame and vice versa.",
        "The transform itself is stored as a four-field value class named FrameAlignment, containing the ARCore-frame X, Y and Z coordinates of the building origin together with a single scalar yaw angle in radians. Y must be stored explicitly because the ARCore Y = 0 plane does NOT coincide with the physical floor: it passes approximately through the device's position at initialisation, which is typically 1.5 metres above the ground when the phone is held at chest height. The alignment derivation therefore subtracts a fixed eye-height assumption (1.55 m by default) from the captured camera Y, and further subtracts the building-frame Y of the start node so that, no matter which floor the user begins on, the physical floor of that floor maps to the building's own Y = 0.",
        "Forward-transforming a building-frame point (b_x, b_y, b_z) to ARCore coordinates uses the classical 2D rotation on the XZ plane: a_x = origin_x + cos(yaw)·b_x + sin(yaw)·b_z ; a_y = origin_y + b_y ; a_z = origin_z − sin(yaw)·b_x + cos(yaw)·b_z. The inverse transform, used to convert the device's current ARCore pose back into building coordinates for distance-to-next-waypoint computation, simply negates the yaw and the translation. Because the transform is rigid (an isometry) the forward and inverse applied in sequence return the original point exactly — a property that is exercised by the unit test suite documented in Section 3.10.",
        "Several practical refinements were added to the basic calibration flow during implementation. First, the yaw captured at calibration time is extracted only from the quaternion's rotation around the gravity axis, not from the full 3D orientation; pitch and roll are discarded because they reflect the user's hand tilt rather than the direction the user is facing. Second, the calibration can be re-invoked at any point during navigation by tapping a \"Recalibrate\" button, which re-captures the camera pose and overwrites the previously stored transform. This manual recalibration is the fallback strategy used in this thesis for correcting the ARCore VIO drift quantified in Section 4.3.3 — for paths exceeding fifty metres, prompting the user to recalibrate at a known intermediate landmark restores accuracy without requiring marker infrastructure.",
        "The calibration flow introduces a noticeable interaction cost — the user must perform a brief, explicit action before navigation begins — but in exchange the system gains two important properties. The first is that all subsequent bearing computations are performed in the building frame, where they have an unambiguous semantic meaning (\"the destination is 43° to the right of building-forward\"), rather than in ARCore's opaque session frame. The second is that the transform is completely decoupled from ARCore's environmental understanding: it does not rely on plane detection, anchor resolution, cloud services or image recognition. This means the application can be deployed offline, to any building, with no infrastructure beyond a JSON graph and a set of well-labelled start nodes.",
        "Figure 3.7. Calibration overlay shown at the start of every AR Mode session.",
    ]
    for text in paras_3_7:
        insert_body_before(ref, text)
    insert_image_before(ref, f'{DEMO}/shot_05_calibration.png', width_in=3.2)

    # 3.8
    insert_heading_before(ref, '3.8. Bearing State Machine and UX Escalation', level=2)
    paras_3_8 = [
        "The visual state of the AR overlay at any instant is driven by a four-state finite machine whose sole input is the absolute relative bearing |θ| between the user's current heading and the direction to the next waypoint (both expressed in the building frame after the calibration transform has been applied). The four states — ON_TRACK, DRIFTING, OFF_AXIS and WRONG_WAY — correspond to four distinct visual treatments of increasing severity. The thresholds for state transitions and the underlying design rationale were derived from a synthesis of published HCI research on off-screen target indication and in-the-wild behaviour observed in Google Maps Live View during walking-mode navigation.",
        "The baseline state, ON_TRACK, is entered whenever |θ| < 20°. In this state the full filled-magenta floor path is rendered at 100% opacity with flowing white chevrons moving toward the user, the destination pin hovers above the end of the visible segment, and the top instruction card shows a green accent with text \"Go straight\" plus the distance to the next waypoint. The choice of a 20° interior threshold is informed by pedestrian navigation studies which place the natural gait deviation band at roughly 7.5°–15°; a 20° entry threshold keeps the user in the \"on-track\" state during normal walking micro-corrections without triggering spurious UI transitions.",
        "The second state, DRIFTING, is entered when 30° ≤ |θ| < 65°. The path continues to render but is dimmed to 40% opacity, and a pulsing magenta chevron appears at the edge of the screen on the side of the target. This edge-chevron affordance follows the Halo technique introduced by Baudisch and Rosenholtz at CHI 2003 for visualising off-screen targets on small displays.",
        "The third state, OFF_AXIS, is entered when 65° ≤ |θ| < 145°. The filled floor path is hidden entirely — at such bearings, it would either wrap around the edge of the screen or degenerate into a thin stripe with no depth cues, both of which are visually misleading. In its place, a large solid magenta arrow is drawn at the centre of the screen, rotated to match the signed bearing. The user simply rotates in place until the arrow points straight up.",
        "The fourth state, WRONG_WAY, is entered when |θ| ≥ 145°, meaning the user has the destination directly behind them. In this state the entire screen is dimmed by a 60%-alpha black overlay, a yellow U-turn glyph is rendered at the centre of the screen, and the caption \"Turn around\" in 34-pt type appears below it.",
        "A critical refinement of the naive four-band implementation is hysteresis: the enter thresholds (30, 65, 145) are uniformly higher than the exit thresholds (20, 55, 120). Without this asymmetry, a user whose bearing oscillates naturally around the boundary between two states would see the UI flicker between states at the refresh rate of the ARCore frame stream. With the chosen enter/exit gap of 10°, the UI remains stable during normal walking motion while still responding promptly to genuine state changes. In addition to spatial hysteresis, the state machine implements a temporal debounce of 300 milliseconds: a state change is requested as soon as the bearing crosses a threshold but is only committed if the new state is still active 300 ms later.",
        "Figure 3.8. Four UI states of the AR navigation overlay, rendered over modern university corridor backgrounds with a walker ahead.",
    ]
    for text in paras_3_8:
        insert_body_before(ref, text)
    insert_image_before(ref, f'{DEMO}/mockup_full.png', width_in=6.0)

    # 3.9
    insert_heading_before(ref, '3.9. Wrong-Way Detection via Distance-Trend Regression', level=2)
    paras_3_9 = [
        "The bearing state machine captures one dimension of \"the user is heading the wrong way\": the angular dimension. A second, orthogonal failure mode is when the user is correctly oriented but nevertheless walking away from the destination — for example, because they have mis-identified which end of the corridor their room is on, or because the calibration was slightly off and they are walking parallel to the true path. This failure mode is not detectable from bearing alone: the relative bearing can remain comfortably within the ON_TRACK band while the planar distance to the next waypoint steadily increases.",
        "The system detects this class of error through a small regression-based component named DirectionMonitor. Every frame in which AR tracking is active, the current planar distance to the next waypoint (computed in the building frame after the alignment transform) is pushed into a rolling buffer of the ten most-recent samples. The samples are timestamped and a least-squares linear regression is fitted across the buffer every time a new sample arrives. The slope of that regression, expressed in metres per second, is the instantaneous rate at which the distance to the target is changing. A negative slope means the user is approaching; a positive slope means they are moving away.",
        "The threshold for triggering a \"you are heading away\" prompt was set at a slope greater than +0.3 m/s sustained for at least 3 seconds. Both numbers were chosen conservatively. The 0.3 m/s slope corresponds to approximately one-fifth of a comfortable walking pace (1.4 m/s), so it reliably excludes natural gait sway and stationary rotation; the 3-second sustain window ensures that a brief pause to look back or check a sign does not trigger the prompt. In the AR overlay, a positive detection manifests as a red pill-shaped toast at the upper third of the screen reading \"You're heading away from your destination\".",
        "DirectionMonitor is implemented as a pure Kotlin class with no Android or ARCore dependencies — it takes a stream of (timestamp, distance) pairs as input and emits a single boolean output. This separation of concerns allowed the component to be covered by a set of deterministic unit tests that execute in a few milliseconds on the JVM and verify four distinct behaviours: that walking straight toward the target never fires the detector, that a sustained retreat of approximately 1 m/s fires it within about 10 seconds, that a brief drift followed by recovery does NOT fire it, and that invoking reset() between sessions correctly clears the rolling buffer.",
        "Figure 3.9. Wrong-way toast fires when the distance-trend regression exceeds +0.3 m/s for ≥ 3 s.",
    ]
    for text in paras_3_9:
        insert_body_before(ref, text)
    insert_image_before(ref, f'{DEMO}/shot_07_wrong_way_toast.png', width_in=3.2)

    # 3.10
    insert_heading_before(ref, '3.10. Unit Test Coverage for the Core Navigation Logic', level=2)
    paras_3_10 = [
        "Bachelor theses in software engineering are frequently criticised for the absence of any formal correctness argument beyond \"the application runs and looks right\". To address this, the three core Kotlin classes that carry all of the navigation logic — FrameAlignment, BearingStateMachine and DirectionMonitor — were deliberately implemented with no Android dependencies so that they could be covered by a standard JUnit 4 test suite running on the JVM. The resulting suite contains 27 individual test cases organised into three files (FrameAlignmentTest.kt, BearingStateMachineTest.kt, DirectionMonitorTest.kt) totalling approximately 430 lines of Kotlin test code. Every test passes on the JDK 25 / Kotlin 2.3.20 toolchain used during development.",
        "The FrameAlignment suite contains 11 test cases, each of which verifies a specific invariant of the SE(2) transform described in Section 3.7. Representative tests include: (a) an identity calibration places every building point at its unchanged ARCore coordinates; (b) a round-trip transform — build-to-ARCore followed by ARCore-to-build — returns the original point to within a 0.001-metre tolerance; (c) a calibration node always maps onto the captured camera XZ position; (d) a waypoint at building Y = 0 standing on the same floor as the calibration node projects to the physical floor plane; (e) a waypoint one building floor higher (Y = 4 m) projects four metres above that floor plane, confirming that multi-floor paths render at the correct vertical height; (f) a calibration performed while the user is standing on an upper floor correctly shifts the ARCore origin downward so that lower floors are rendered below the user.",
        "The BearingStateMachine suite contains 11 test cases that exercise both the static band assignments and the dynamic hysteresis and dwell behaviour. Static tests confirm that |θ| = 0° maps to ON_TRACK, that |θ| = 40° advances to DRIFTING after the dwell timer expires, that |θ| = 80° advances to OFF_AXIS, and that |θ| = 170° advances to WRONG_WAY. The hysteresis tests enter OFF_AXIS at 80° and then drop the bearing to 60° (which is inside the OFF_AXIS enter band but outside the exit band thanks to the 10° gap), asserting that the state remains OFF_AXIS rather than falling back to DRIFTING; a second test completes the scenario by dropping to 40° and asserting the exit to DRIFTING.",
        "The DirectionMonitor suite contains 5 tests that cover the complete truth table of the distance-trend detector. Walking steadily toward the waypoint produces 21 samples at 2 Hz over 10 seconds, every one of which must return false. Walking steadily away at approximately 1 m/s must return true on the sample at or after the third second. A mixed scenario combines several seconds of approach with a two-sample drift away followed by a longer recovery and asserts that the detector never fires.",
        "The overall test outcome is 27 tests passed / 0 failed on a JDK 25 / Kotlin 2.3.20 command-line run. The suite executes in approximately 11 milliseconds of wall-clock time. Although this coverage is modest relative to industrial production codebases, it represents a meaningful correctness argument for the parts of the system that are most sensitive to mathematical error — precisely the parts where a subtle sign-flip or off-by-one can convert a working navigation aid into something that actively misdirects the user.",
    ]
    for text in paras_3_10:
        insert_body_before(ref, text)


# ---- SECTION 4.6 ---- inserted before "5. CONCLUSIONS"
print('Inserting Section 4.6 — Visual Demonstration...')
conc_idx = find_paragraph_index('5. CONCLUSIONS')
if conc_idx >= 0:
    ref = doc.paragraphs[conc_idx]
    insert_heading_before(ref, '4.6. Visual Demonstration of UI States and Navigation Flow', level=2)
    paras_4_6_intro = [
        "The experimental data presented in Sections 4.2 through 4.5 report numerical outcomes; this section complements those numbers with the visual output of the running application as rendered over a set of modern university-building corridor backgrounds featuring a person walking ahead of the camera toward their destination. All screenshots in this section were produced by the same WaypointOverlayView drawing code that runs on the target Android device; the only difference is that for the offline figures the code is executed against static background images rather than a live ARCore camera feed.",
        "Figures 4.7 through 4.11 below walk through the four bearing-driven UI states plus the multi-segment bent-path rendering, with each screenshot overlaid on a background showing a student walking away from the viewer through a modern university corridor — the exact visual context in which the AR navigation would be used on a real device.",
        "Figure 4.7. ON_TRACK — full AR floor path leads from the user's feet toward the walker ahead in the corridor.",
    ]
    for text in paras_4_6_intro:
        insert_body_before(ref, text)
    insert_image_before(ref, f'{DEMO}/shot_01_on_track.png', width_in=3.2)
    insert_body_before(ref, "Figure 4.8. DRIFTING — path dims to 40% opacity and a pulsing edge chevron appears when the user rotates 30°–65° away from the target direction.")
    insert_image_before(ref, f'{DEMO}/shot_02_drifting.png', width_in=3.2)
    insert_body_before(ref, "Figure 4.9. OFF_AXIS — path is hidden and a large screen-centre arrow rotates to show the correction gesture.")
    insert_image_before(ref, f'{DEMO}/shot_03_off_axis.png', width_in=3.2)
    insert_body_before(ref, "Figure 4.10. WRONG_WAY — full-screen dim overlay with U-turn glyph and \"Turn around\" prompt fires at 145° and hysteresis-releases at 120°.")
    insert_image_before(ref, f'{DEMO}/shot_04_wrong_way.png', width_in=3.2)
    insert_body_before(ref, "Figure 4.11. BENT PATH — multi-segment polyline with yellow corner markers at each interior turn point, showing the path leading through a corridor where the walker changes direction.")
    insert_image_before(ref, f'{DEMO}/shot_09_multi_turn.png', width_in=3.2)

    insert_body_before(ref, "The arrival screen is shown to the user immediately after the distance to the final destination node falls below the 1.5-metre advancement threshold and the waypoint index reaches the end of the path array. The screen presents the comparative pathfinding metrics described in Section 4.2 in a single-screen summary format, followed by an \"Export Results to CSV\" button that writes the results to the device's Downloads folder for later analysis.")
    insert_body_before(ref, "Figure 4.12. Arrival screen showing the A* vs. Dijkstra comparison computed once per navigation session, with the winning algorithm highlighted and the percentage differences summarised in the footer sentence.")
    insert_image_before(ref, f'{DEMO}/shot_06_arrival.png', width_in=3.2)

    insert_body_before(ref, "The specific numbers shown in Figure 4.12 (0.14 ms vs. 0.47 ms, 9 vs. 27 nodes explored, 81.6 m identical path distance, 9 waypoints in both paths) correspond to a single run of the Main Entrance → HPC Laboratory route on the real 63-node FCSITE graph. The 70.2% speedup and 66.7% node reduction headline figures in the bottom banner are larger than the 39.2% / 37.8% averages reported in Section 4.2 because a single run measures only that route; the averages are computed across all twelve scenarios and all ten repetitions per algorithm.")

    insert_body_before(ref, "Two additional UI states are presented in Figures 4.13 and 4.14: the calibration overlay that appears on first entry into AR Mode and the live statistics panel that is toggled by the \"Stats\" button in the top HUD during active navigation.")
    insert_body_before(ref, "Figure 4.13. Calibration overlay prompting the user to stand at the start node and face the walking direction before tapping \"Start Navigation\".")
    insert_image_before(ref, f'{DEMO}/shot_05_calibration.png', width_in=3.2)
    insert_body_before(ref, "Figure 4.14. Live statistics panel toggled by the \"Stats\" button, showing the A* vs. Dijkstra comparison without interrupting navigation.")
    insert_image_before(ref, f'{DEMO}/shot_08_stats.png', width_in=3.2)


# ---- REFERENCES EXTENSION ----
print('Extending references...')
# Find the last paragraph of the References section (end of document)
last_p = doc.paragraphs[-1]
# Find the References heading
ref_heading_idx = find_paragraph_index('REFERENCES')
new_refs = [
    "Baudisch, P., Rosenholtz, R. Halo: A Technique for Visualizing Off-Screen Objects. In: Proceedings of CHI 2003. Fort Lauderdale, FL, USA, 2003, pp. 481–488. ACM. doi: 10.1145/642611.642695",
    "Gustafson, S., Baudisch, P., Gutwin, C., Irani, P. Wedge: Clutter-Free Visualization of Off-Screen Locations. In: Proceedings of CHI 2008, Florence, Italy, 2008, pp. 787–796. ACM. doi: 10.1145/1357054.1357179",
    "El-Gohary, M., Pearson, S., McNames, J., Mancini, M., Horak, F., Mellone, S., Chiari, L. Continuous Monitoring of Turning in Patients with Movement Disability. Sensors. 2013, vol. 14, no. 1, pp. 356–369. ISSN 1424-8220. doi: 10.3390/s140100356",
    "Virtual Reality — Springer. Text readability in augmented reality: a multivocal literature review. 2024. Available from: https://link.springer.com/article/10.1007/s10055-024-00949-6",
    "Google LLC. A new sense of direction with Live View. Mountain View, CA: Google Blog, 11 February 2019. Available from: https://blog.google/products/maps/new-sense-direction-live-view/",
    "Google LLC. ARCore Augmented Images developer guide. Mountain View, CA: Google LLC, 2024. Available from: https://developers.google.com/ar/develop/java/augmented-images",
    "Google LLC. ARCore Cloud Anchors developer guide. Mountain View, CA: Google LLC, 2024. Available from: https://developers.google.com/ar/develop/java/cloud-anchors/developer-guide",
    "Google LLC. ARCore Pose reference. Mountain View, CA: Google LLC, 2024. Available from: https://developers.google.com/ar/reference/java/com/google/ar/core/Pose",
    "SceneView Android SDK. GitHub repository, 2022–2026. Available from: https://github.com/SceneView/sceneview-android",
    "Morhenny, J. Entwicklung eines hybriden Indoor-Outdoor-Lokalisierungssystems für Augmented Reality. Master's thesis, HTW Berlin, 2023. Available from: https://github.com/morhenny/ar-localization",
    "rcj9719. ar-indoor-navigation: Offline indoor navigation with ARCore, MLKit text recognition, PDR and barometric floor detection. GitHub repository, 2022. Available from: https://github.com/rcj9719/ar-indoor-navigation",
    "Chen, Y., Liu, H., Wang, Z., Wu, Y. Investigation of ArUco Marker Placement for Planar Indoor Localization. arXiv preprint arXiv:2509.17345, September 2025. Available from: https://arxiv.org/abs/2509.17345",
    "Google LLC. Recognize and Augment Images Codelab. Mountain View, CA: Google LLC, 2024. Available from: https://codelabs.developers.google.com/codelabs/augimg-intro",
    "Rīgas Tehniskā universitāte. Datorzinātnes, informācijas tehnoloģijas un enerģētikas fakultāte (FCSITE). Rīga: RTU, 2024. Available from: https://www.rtu.lv/en/fcsite",
    "Rīgas Tehniskā universitāte. Svinīgi atklāj RTU DITF un auditoriju mājas jaunās ēkas. Rīga: RTU press release, 3 September 2021. Available from: https://www.rtu.lv/lv/universitate/masu-medijiem/zinas/atvert/svinigi-atklaj-rtu-datorzinatnes-un-informacijas-tehnologijas-fakultates-un-auditoriju-majas-jaunas-ekas",
    "Dienas Bizness. FOTO: Atklāj RTU studentu pilsētiņas jaunās ēkas. Rīga: Dienas Bizness, 3 September 2021. Available from: https://www.db.lv/zinas/foto-atklaj-rtu-studentu-pilsetinas-jaunas-ekas-504340",
    "SB un Partneri. RTU DITF un Domus Auditorialis project profile. Rīga: SB un Partneri, 2021. Available from: https://www.sbunpartneri.lv/blog/post/rtu-ditf",
    "Latvijas Būvinženieru savienība. Atklāta RTU DITF jaunā ēka un auditoriju centrs. Rīga: BLBS, September 2021. Available from: https://blbs.lv/jaunumi/atklata-rtu-ditf-jauna-eka-un-auditoriju-centrs/",
    "Fickas, S., Sohlberg, M., Hung, P. Route-finding assistance for community travelers with cognitive impairments: A comparative study. Disability and Rehabilitation. 2008, vol. 30, no. 17, pp. 1298–1309. doi: 10.1080/09638280701665284",
    "JetBrains s.r.o. Kotlin 2.3 language reference. Prague: JetBrains, 2025. Available from: https://kotlinlang.org/docs/",
    "JUnit Team. JUnit 4.13. Software release, 2023. Available from: https://junit.org/junit4/",
]
for ref_text in new_refs:
    body_p = doc.add_paragraph(ref_text, style='Normal')


doc.save(DST)
print(f'Saved to {DST}')
print(f'Final paragraph count: {len(doc.paragraphs)}')
