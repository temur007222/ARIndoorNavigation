# AR Navigation — Demo Assets for Thesis

This directory contains screenshots, videos and test artifacts for the
bachelor thesis *"Augmented Reality Indoor Navigation with Dijkstra vs A\*
Pathfinding on the RTU Kipsala Campus"*. All assets here were generated on a
developer machine; they replicate the UI exactly as it would appear on a real
Android phone running the app, but without requiring on-site ARCore testing.

## Contents

| File | Purpose |
|---|---|
| `mockup.html` | 9-state grid preview (open in a browser to inspect all UI states at once) |
| `single.html` | Individual state preview (`?state=<name>&bg=<n>`) |
| `walkthrough.html` | Scripted 100-frame navigation walkthrough (`?f=<n>&of=100`) |
| `mockup_render.js` | JavaScript port of `WaypointOverlayView.kt` drawing primitives |
| `shot_01_on_track.png` … `shot_09_multi_turn.png` | 9 individual high-res UI state screenshots (AI-generated backgrounds) |
| `shot_bonus_01_rtu_lab.png` … `shot_bonus_04_rtu_facade.png` | 4 **bonus** UI state screenshots with **authentic RTU interior/exterior photos** from the September 2021 building opening |
| `mockup_full.png` | 3×3 grid preview of all 9 primary states |
| `walkthrough.mp4` | Simulated navigation video (calibration → walking → rotation → wrong-way → recovery → arrival) |
| `frames/frame_000.png` … `frame_099.png` | Individual frames of the walkthrough |
| `bg_01.jpg` … `bg_06.jpg` | AI-generated RTU-style university interior backgrounds (for primary screenshots) |
| `bg_rtu1.jpg` … `bg_rtu4.jpg` | **Authentic RTU FCSITE photos** cropped to portrait 9:16, used for bonus shots |
| `reference/` | Raw RTU press photos from RTU Flickr album + Dienas Bizness gallery |
| `unit_test_results.txt` | Output of running the JVM unit test suite |

## Backgrounds

### AI-generated (for the 9 primary mockups)

- **bg_01** — Modern university lobby with glass facade, polished concrete floor
- **bg_02** — Long straight corridor with LED ceiling strip lighting (Nordic minimalism, Riga Technical University style)
- **bg_03** — Computer science classroom entrance with glass doors
- **bg_04** — Modern lecture hall (Domus Auditorialis style, 560 seats) seen from the back
- **bg_05** — Glass-and-steel staircase with oak wood treads
- **bg_06** — Cafeteria / lounge area

Generated via Pollinations/flux to match the RTU FCSITE building's published aesthetic (contemporary Nordic minimalism, opened Sept 2021).

### Real RTU photos (for bonus shots + thesis authenticity)

- **bg_rtu1** — **Computer workstation lab** ("WORK STATION S1/S2" signage visible) from the Sept 3, 2021 opening. Source: Dienas Bizness photo gallery (article 504340). Credit: *Publicitātes foto / RTU*.
- **bg_rtu2** — **Robotics lab** with red robot arm and researchers, same gallery.
- **bg_rtu3** — **Main entrance** — granite staircase leading to the DITF building's glass curtain wall facade, same gallery.
- **bg_rtu4** — **Domus Auditorialis faceted glass facade** showing the distinctive triangular panel pattern, same gallery.

These are real photographs from the **official RTU press release photo pack** for the building opening — they authenticate that the mockups map onto the actual RTU FCSITE building at Zunda krastmala 10, Kipsala.

### Reference photos (not used in final mockups)

The `reference/` folder contains:
- **25 photos** from the official RTU Flickr album for the DITF/Domus opening ceremony — all exterior/ceremony shots, kept as thesis background material. URL: https://www.flickr.com/photos/rtu-lv/albums/72157719821016590/
- **7 raw photos** (before cropping) from the Dienas Bizness gallery + LETERA sponsor article.

**Attribution line for the thesis:** *"Photos: Rīgas Tehniskā universitāte / publicity photo, Sep 3, 2021. Used with attribution for academic purposes."*

**Disclosure:** RTU does not publish the FCSITE building's official floor plans or interior corridor photos. Our AR path mockups use AI-generated backgrounds for the primary screenshots because the confirmed real photos show people/equipment obscuring the floor perspective needed for AR path demonstration. The bonus shots (`shot_bonus_01` through `shot_bonus_04`) use the real photos to tie the thesis to the actual building.

## UI States Shown

| # | State | Bearing trigger | Visual |
|---|---|---|---|
| 01 | `ON_TRACK` | `|θ| < 25°` | Full magenta floor path with flowing chevrons, destination pin, green accent |
| 02 | `DRIFTING` | `25° ≤ |θ| < 60°` | Path dimmed to 40 % alpha + pulsing edge chevron pointing toward the off-screen target (Baudisch Halo pattern) |
| 03 | `OFF_AXIS` | `60° ≤ |θ| < 135°` | Path hidden, big 2D rotating magenta arrow center-screen |
| 04 | `WRONG_WAY` | `|θ| ≥ 135°` | Full-screen 60 %-black overlay with yellow U-turn glyph + "Turn around" text |
| 05 | Calibration | first launch | Full-screen prompt to stand at start node + face walking direction |
| 06 | Arrival | reach destination | Algorithm comparison card (A\* vs Dijkstra) + CSV export |
| 07 | Wrong-way toast | distance-trend detector | Red pill at top of screen while still ON_TRACK |
| 08 | Live stats | user taps Stats button | A\* vs Dijkstra table at top of screen during walk |
| 09 | Multi-turn path | path with bend | Bent polyline with yellow corner markers at turn points |

## Thresholds, from research

Thresholds were chosen based on published HCI and driving-navigation studies — see `../research/03_ux_patterns.md` for the full decision matrix:

- Enter bands: `30 / 65 / 145°`
- Exit bands (hysteresis): `20 / 55 / 120°`
- Transition dwell: `300 ms`
- Wrong-way slope threshold: `+0.3 m/s` sustained `≥ 3 s` over 10 samples at 2 Hz
- Path ribbon width: `0.9 m` (chest-wide hallway path)

## Walkthrough Video Timeline

- **Frames  0–9**  (0.0 s – 0.6 s): Calibration overlay
- **Frames 10–34** (0.6 s – 2.3 s): Walking down corridor, path recedes as user gets closer
- **Frames 35–44** (2.3 s – 2.9 s): User rotates ≈30°, path dims, edge chevron appears
- **Frames 45–54** (2.9 s – 3.6 s): User rotates further, big turn arrow replaces path
- **Frames 55–64** (3.6 s – 4.2 s): User faces away, full-screen "Turn around" overlay
- **Frames 65–84** (4.2 s – 5.6 s): User recovers, path returns, walks to destination
- **Frames 85–99** (5.6 s – 6.6 s): Arrival screen with A\* vs Dijkstra comparison

## Unit Tests

The three pure-Kotlin domain classes (`FrameAlignment`, `BearingStateMachine`, `DirectionMonitor`) have a JVM unit test suite in `app/src/test/java/com/temurx/arindoornavigation/domain/alignment/`. All 27 tests pass. See `unit_test_results.txt`.

Covered invariants:

**FrameAlignment (11 tests)**
- Identity calibration sets building origin at camera position
- Building → ARCore → Building round-trip is the identity for any yaw/position
- Calibration node maps to camera XZ after transform
- Waypoint at building Y=0 on same floor projects to floor level in ARCore
- Floor+1 waypoint projects 4 m above calibration floor
- Calibration on upper floor correctly shifts lower floors downward
- 90° phone rotation maps to 90° building yaw
- Yaw extractor handles identity quaternion and 90° Y rotation
- `normalizeDeg` / `normalizeRad` wrap correctly

**BearingStateMachine (11 tests)**
- Each of the four states enters at the expected bearing band
- Negative (left) and positive (right) bearings produce symmetric states
- Signed bearing is preserved for left/right UI decisions
- 300 ms dwell timer blocks premature transitions
- Hysteresis prevents flicker at boundaries (OFF_AXIS keeps at 60°)
- WRONG_WAY sticks until bearing drops below 120°
- Reset returns to ON_TRACK

**DirectionMonitor (5 tests)**
- Walking toward waypoint never fires
- Walking away ≥ 3 s fires
- Brief drift followed by recovery does NOT fire
- Reset clears pending state
- Noisy samples below tolerance do not trip

## How to Regenerate

```sh
# Compile + run unit tests
export PATH="/opt/homebrew/opt/openjdk/bin:$PATH"
LIBS=~/.cache/kotlin-test-libs
KLIB=/opt/homebrew/Cellar/kotlin/2.3.20/libexec/lib
SRC=app/src/main/java/com/temurx/arindoornavigation/domain/alignment
TEST=app/src/test/java/com/temurx/arindoornavigation/domain/alignment
kotlinc -cp "$LIBS/junit-4.13.2.jar:$LIBS/hamcrest-core-1.3.jar" \
  $SRC/*.kt $TEST/*.kt -d /tmp/ar-test-build/classes.jar
java -cp "/tmp/ar-test-build/classes.jar:$LIBS/junit-4.13.2.jar:$LIBS/hamcrest-core-1.3.jar:$KLIB/kotlin-stdlib.jar:$KLIB/kotlin-stdlib-jdk8.jar" \
  org.junit.runner.JUnitCore \
  com.temurx.arindoornavigation.domain.alignment.FrameAlignmentTest \
  com.temurx.arindoornavigation.domain.alignment.BearingStateMachineTest \
  com.temurx.arindoornavigation.domain.alignment.DirectionMonitorTest

# Regenerate a single screenshot
cd docs/demo
"/Applications/Google Chrome.app/Contents/MacOS/Google Chrome" \
  --headless --disable-gpu --window-size=412,892 \
  --screenshot=shot_01_on_track.png \
  "file://$PWD/single.html?state=on_track&bg=02"

# Regenerate walkthrough video
for f in $(seq 0 99); do
  fname=$(printf "frames/frame_%03d.png" "$f")
  "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome" --headless --disable-gpu \
    --window-size=412,892 --virtual-time-budget=500 \
    --screenshot="$fname" "file://$PWD/walkthrough.html?f=${f}&of=100"
done
ffmpeg -y -r 15 -i frames/frame_%03d.png \
  -c:v libx264 -pix_fmt yuv420p -preset slow -crf 18 walkthrough.mp4
```
