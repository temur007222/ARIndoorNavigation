# Android AR Indoor Navigation: Open Source & Commercial Survey

## Executive Summary

The Android AR indoor navigation space in 2025-2026 has consolidated around three localization strategies: (1) **visual fiducial markers** (ArUco / QR / Augmented Images) as the dominant cheap, reliable anchor, (2) **ARCore Cloud Anchors + Geospatial API** as Google's "do everything" path, and (3) **sensor fusion** (VIO + BLE + magnetic + barometer) for commercial-grade accuracy. Path rendering has almost universally settled on **3D polylines / arrow chains drawn as world-space anchors in ARCore/SceneView**.

The Kotlin/SceneView pool of *current* code is small, which is actually good for a thesis: you can legitimately claim novelty on the Android-native side.

## 1. Open-Source Projects on GitHub

### Current, Kotlin-native, worth reading

**morhenny/ar-navigation** — [github.com/morhenny/ar-navigation](https://github.com/morhenny/ar-navigation) — ~31 stars, 100% Kotlin. Uses **ARCore Cloud Anchors** plus the **ARCore Geospatial API**. Path rendering is done with **SceneView** drawing 3D nodes.

**morhenny/ar-localization** — [github.com/morhenny/ar-localization](https://github.com/morhenny/ar-localization) — ~9 stars, 100% Kotlin, **ships with the author's Master's thesis PDF** (HTW Berlin). This is the most academically useful repo: it regularly re-resolves Cloud Anchors to re-calibrate ARCore drift.

**rcj9719/ar-indoor-navigation** — [github.com/rcj9719/ar-indoor-navigation](https://github.com/rcj9719/ar-indoor-navigation) — ~55 stars, 100% Java. Offline-first design: MLKit text recognition on room-number plates for localization, accelerometer for step counting, magnetometer for heading, barometer for floor detection.

**pallavi-srikhakollu/IndoorNavigationWithArCore** — Java, ARCore image detection for anchor points, SQLite for route data.

### Unity-based (ideas only)

**Oscheibe/ARIndoorNav** — TH Köln campus Gummersbach thesis project. Interesting because it uses **glass plates beside doors as Augmented Images** for initial localization, then runs ARCore VIO drift against a pre-built Unity scene model.

### Official samples

**google-ar/arcore-android-sdk** — Contains `hello_ar_kotlin`, `persistent_cloud_anchor_java`, and `geospatial_java` samples.

**SceneView/sceneview-android** — ~1,100 stars, actively maintained through 2026, Kotlin, Jetpack Compose support. This is the **de facto replacement for the archived Sceneform**.

### Star-count reality check

Almost no indoor-AR-nav repo on GitHub has >100 stars. The ecosystem is dominated by thesis/capstone projects that stop being updated after graduation. This is a genuine *gap* you can position your thesis against.

## 2. Academic Papers (2020-2026)

**Tang et al., "BIM-Based Indoor Navigation Using End-to-End Visual Localization and ARCore," Transactions in GIS, 2025** — Uses a BIM model as the world reference, trains an end-to-end neural visual localizer against rendered views of the BIM, and hands the resulting 6-DoF pose to ARCore for drift-free tracking.

**"Adaptive AR Navigation: Real-Time Mapping for Indoor Environment Using Node Placement and Marker Localization," MDPI Information 16(6), 2025** — [mdpi.com/2078-2489/16/6/478](https://www.mdpi.com/2078-2489/16/6/478). Combines NavMesh with A* pathfinding on top of ARCore, with marker-based re-localization nodes.

**"Investigation of ArUco Marker Placement for Planar Indoor Localization," arXiv:2509.17345, Sep 2025** — Gives concrete RMSE numbers for monocular ArUco localization: **2.75 cm × 5.16 cm RMSE at 1.33 m height**, degrading to ~45 cm at 3 m. Key finding: **at least 5 visible markers** needed for high reliability.

## 3. Commercial SDKs

**IndoorAtlas** — [indooratlas.com/solutions/indooratlas-ar/](https://www.indooratlas.com/solutions/indooratlas-ar/). Core tech: **patented geomagnetic fingerprinting** fused with BLE, Wi-Fi RTT/FTM, barometer, PDR, and ARCore/ARKit VIO. Claimed accuracy ~2 m.

**MapsIndoors (MapsPeople)** — Built on Mapbox GL. The AR layer is a turn-by-turn overlay rather than a true 3D path anchored in world space.

**Situm** — Fuses BLE + magnetic + Wi-Fi + inertial, claims <5 m with no extra hardware.

**ARway (ARway.ai)** — Marker-first ("visual marker tracking with cm precision") combined with AI-driven auto-generation of 3D spatial maps from 2D floorplans.

**ViewAR** — Runs a "Tracking Fusion System" that merges weak 2D inputs (Apple Indoor Maps, BLE beacons, ceiling antennas, compass) with VIO. Powers the Technical Museum Vienna's installation.

**Wikitude (Qualcomm)** — **Shut down September 21, 2024.** Do not start a thesis on Wikitude.

### Pattern across commercial SDKs

Every serious commercial product **fuses at least two modalities**: VIO for smoothness, and one of {magnetic, BLE, Wi-Fi FTM, visual markers} for absolute position. **No commercial vendor trusts ARCore alone for indoor nav** — drift over distance is the universal failure mode.

## 4. Cross-Cutting Findings

**Localization — the dominant patterns:**
1. **Augmented Images / ArUco / QR markers** on known points (door plates, room signs). Cheap, offline, re-localizes drift. ~3-5 cm at close range.
2. **ARCore Cloud Anchors** — Google's VPS, ~1 m accuracy, network-required, no multi-floor metadata.
3. **ARCore Geospatial API** — for bridging indoor/outdoor. Essentially unusable deep inside buildings.
4. **Sensor fusion** (magnetic + BLE + VIO) — commercial default; infeasible for a BSc without infrastructure.

**Path rendering — the dominant patterns:**
- Almost all projects use a **chain of 3D arrow/chevron nodes placed as ARCore anchors along a pre-computed path**, refreshed as the user walks. SceneView/Filament handles the rendering.
- 2D overlay/HUD projection is rare in current work; it's considered worse UX than world-anchored arrows.

**Multi-floor — the dominant patterns:**
- **Barometer-based floor detection** + per-floor navmesh graph + stair/elevator transition nodes.
- **Per-floor anchor set** — re-localization on every floor change.

**Admitted failure modes across the literature:**
- ARCore VIO drift accumulating past ~30 m without re-localization.
- Cloud Anchors failing in low-feature corridors, and needing network.
- BLE/Wi-Fi achieving only 1-5 m — not good enough to render an AR arrow that lands on the correct side of a doorway.
- Feature-poor environments (blank walls, glass, reflective floors) breaking SLAM entirely.

## 5. Recommendation: "What to Copy From Whom"

For a BSc thesis at RTU Riga in 2026, the practical, defensible architecture is:

1. **Rendering layer: SceneView (sceneview-android)** — Kotlin, Compose-friendly, still maintained. Do not use Sceneform (archived). Already in your gradle: `io.github.sceneview:arsceneview:2.2.1`.
2. **Localization primitive: ARCore Augmented Images** printed and mounted at known points (door plates). Cite the arXiv:2509.17345 RMSE numbers to justify marker density (target 5 markers visible from any position). Gives **offline operation**.
3. **Drift correction loop:** follow morhenny's "re-resolve on every marker sighting" pattern.
4. **Graph + pathfinding:** already have Dijkstra + A*. Cite MDPI 2025 adaptive-navmesh paper for context.
5. **Path visual:** chain of chevron arrow nodes anchored in world space, animated forward.
6. **Multi-floor:** per-floor graph with elevator/stair transition nodes.

**What to explicitly NOT do:** Unity (outside your scope), Cloud Anchors (network dependency is a thesis risk), Wikitude (dead), BLE beacons (infrastructure cost), pure dead-reckoning (unbounded drift).

**Thesis novelty angle:** "Current open-source Android-native AR indoor navigation is fragmented, mostly Java/Sceneform, and rarely addresses drift over distances >20 m. This work presents a Kotlin/SceneView implementation using ARCore Augmented Images as periodic re-localization anchors, with quantitative drift measurements on a multi-floor campus." There is no strong recent Kotlin/SceneView + marker-reloc repo on GitHub — that's a real gap.
