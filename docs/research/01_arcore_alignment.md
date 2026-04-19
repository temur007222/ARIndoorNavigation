# ARCore Heading Alignment for Indoor Navigation: A Solutions Report

*Research date: 2026-04-11 | Target: 1-month solo BSc thesis*

## The Core Problem

ARCore's world frame is anchored to wherever the phone initializes: the origin is the first camera pose, +Y is gravity-aligned (good), but the yaw (rotation around vertical) is arbitrary — it's whichever way the phone happened to be facing when tracking started. A building graph stored in, say, "meters east of NW corner, meters north of NW corner" has its own origin and its own "north". You need a rigid 2D transform `T_building_from_arcore` = (translation x, z) + yaw θ to convert ARCore poses into building coordinates (and vice versa for rendering waypoints). Without it, your arrow points to a random wall.

Formally, you need one correspondence that fixes position AND one that fixes orientation — or equivalently, one pose (position + heading) at a known building location. Everything below is a different way of obtaining that one pose.

---

## 1. ARCore Cloud Anchors (Hosted + Resolved)

**How it solves alignment.** You (the developer) walk to a known spot in the building — say, the main lobby doorway — host a cloud anchor there, and store its ID in your backend alongside its known building coordinate and heading. On app start, the user opens the camera, ARCore uploads visual features, and the anchor is *resolved*: you get back an `Anchor` whose `getPose()` gives you the 6-DoF pose of that known lobby point *in the current ARCore session's frame*. That is exactly the correspondence you need. You then compute:

```kotlin
// Pose of the known anchor in current ARCore session
val arcorePoseOfAnchor = resolvedAnchor.pose
// Known pose of that anchor in the building frame (from your DB)
val buildingPoseOfAnchor = Pose(buildingTx, buildingTy, buildingTz, buildingQuat)
// Transform: building_from_arcore = buildingPoseOfAnchor * arcorePoseOfAnchor^-1
val buildingFromArcore = buildingPoseOfAnchor.compose(arcorePoseOfAnchor.inverse())
```

`Pose.compose()` and `Pose.inverse()` are standard on `com.google.ar.core.Pose` ([Pose reference](https://developers.google.com/ar/reference/java/com/google/ar/core/Pose)). The docs state: *"The result of composing one pose with another satisfies the relationship: result.toMatrix() == this.toMatrix() * rhs.toMatrix()"*.

**Hosting code** ([developer guide](https://developers.google.com/ar/develop/java/cloud-anchors/developer-guide)):

```kotlin
val config = Config(session)
config.cloudAnchorMode = Config.CloudAnchorMode.ENABLED
session.configure(config)
// ...later, when user taps to place:
session.hostCloudAnchorAsync(localAnchor, ttlDays = 365) { cloudId, state ->
    if (state == CloudAnchorState.SUCCESS) saveToBackend(cloudId, buildingPose)
}
```

Before hosting, Google strongly recommends guiding the user to sweep the camera and calling `Session.estimateFeatureMapQualityForHosting()` until it returns `GOOD`: *"Likely sufficient for ARCore to successfully resolve a Cloud Anchor with a high degree of accuracy"* (SUFFICIENT means reduced accuracy; INSUFFICIENT means avoid).

**Latency & indoor reality.** Google's latency target is "10 seconds @ 95 percentile", but a well-known [GitHub issue #458](https://github.com/google-ar/arcore-android-sdk/issues/458) reports 20s hosting times. Resolves should be faster. Rate limits: 30 host/min and 300 resolve/min per project. Persistent anchors last 1–365 days ([InfoQ, ARCore 1.20](https://www.infoq.com/news/2020/10/android-ARCore-cloud-anchors/)); the free tier with API-key-only auth caps at 24h.

**Accuracy / limitations.**
- Works indoors *if* the scene has rich visual texture. Blank corridors, glossy floors, repeated wallpaper → INSUFFICIENT. ARCore hosting *"works best when the environment has lots of unique features … avoid plain or dimly lit spaces"*.
- Lighting changes between hosting and resolving (day vs. night, lights off) degrade resolve success.
- If you host many anchors in a small area, resolve latency goes up because ARCore has more candidates to match.
- No published accuracy number for indoor Cloud Anchors; community reports suggest 5–20 cm translation and a few degrees of yaw error when hosted with GOOD quality.

**Thesis fit: Excellent.** This is the canonical approach and there are two working references to copy from: Google's [persistent cloud anchors codelab](https://codelabs.developers.google.com/codelabs/arcore-cloud-anchors) and [morhenny/ar-navigation](https://github.com/morhenny/ar-navigation) which combines Cloud Anchors + Geospatial in SceneView. Budget 1 week for integration, 1 week for UX of the "walk to the anchor" capture flow.

---

## 2. ARCore Geospatial API / VPS

**How it's supposed to solve alignment.** `Earth.getCameraGeospatialPose()` returns a `GeospatialPose` with latitude, longitude, altitude, *and* a heading/EUS quaternion that is aligned to true north. If you have that, the yaw problem vanishes — ARCore itself gives you a globally-aligned frame you can map directly to your building graph (which you'd store in geo coords, or with a known lat/lon/bearing for the NW corner).

**Typical outdoor accuracy** (Google's own wording, [Geospatial overview](https://developers.google.com/ar/develop/geospatial)): *"Under typical conditions, VPS can be expected to provide positional accuracy typically better than 5 meters and often around 1 meter, and a rotational accuracy of better than 5 degrees."* A 5° heading error is already borderline for a corridor 20 m long (≈1.7 m lateral drift).

**Does it work indoors?** Not really. VPS *"utilizes a global 3D point cloud derived from Google Street View images"* — and Street View almost never goes inside buildings. Google's own [VPS availability docs](https://developers.google.com/ar/develop/unity-arf/geospatial/check-vps-availability) frame it as: *"VPS coverage is important in areas with low GPS accuracy like indoors … In areas with low GPS accuracy, such as indoor spaces and dense urban environments, the API will rely on VPS coverage."* Translation: indoors you need VPS coverage, and almost no indoor spaces have it. Rooftop and Streetscape Geometry are explicitly *building-exterior* features ([Streetscape codelab](https://developers.google.com/codelabs/arcore-streetscape-geometry-rooftop-anchors)).

**Thesis fit: Poor as a primary solution.** Good as a fallback for *outdoor* approach to the building (e.g., navigate user to the entrance with Geospatial, then hand off to Cloud Anchors inside). Do not bet the thesis on Geospatial working indoors.

---

## 3. QR / ArUco / Augmented Image Initialization — RECOMMENDED

**How it solves alignment.** You print a marker, mount it at a known building pose (fixed lat/lon + wall yaw), and when the user scans it you get the full 6-DoF pose of that marker in the ARCore session frame. Same math as Cloud Anchors — one correspondence, same `compose(inverse())` transform — except zero server, zero cloud dependency, offline-capable. This is the pragmatically best solution for a thesis.

You have three Android-friendly options:

**(a) ARCore Augmented Images (recommended).** Built into ARCore, no OpenCV needed. From the [Augmented Images codelab](https://codelabs.developers.google.com/codelabs/augimg-intro):

```java
if (augmentedImage.getTrackingState() == TrackingState.TRACKING) {
    Anchor anchor = augmentedImage.createAnchor(augmentedImage.getCenterPose());
    // anchor.getPose() is the marker pose in ARCore frame, already
    // with Y up and the marker's local axes aligned to the image plane.
}
```

Build the image DB offline with the `arcoreimg` tool which scores images 0–100 for trackability. Limitation: ARCore tracks up to ~20 images per DB simultaneously and the image must be reasonably textured (a QR code's corner markers work, but a pure-black-and-white QR scores lower than a photographic image).

**(b) ML Kit Barcode Scanning + manual pose.** Detect the QR corners in a camera frame, then run `Frame.hitTest()` through the QR center to get an ARCore anchor on the wall. You lose full orientation from the QR itself — you only get position + surface normal. To recover yaw, use the vector between two QR corners projected onto the wall plane. Works but more fiddly.

**(c) OpenCV ArUco.** `cv::aruco::estimatePoseSingleMarkers` returns rvec/tvec in the OpenCV camera frame ([OpenCV ArUco tutorial](https://docs.opencv.org/4.x/d5/dae/tutorial_aruco_detection.html)). You must then convert to ARCore's camera frame (OpenCV is +X right, +Y down, +Z forward; ARCore is +X right, +Y up, +Z back — flip Y and Z) and compose with `frame.getCamera().getPose()` to get the marker pose in ARCore world. Doable, but Augmented Images gives you the same thing with ~20 lines of code instead of ~200 and with no OpenCV Android NDK build step.

**The transform math, written out once.** Let `M_cam_marker` be the marker pose in the ARCore session frame at the moment of detection (from `augmentedImage.getCenterPose()` — this is already expressed in session frame, not camera frame, because ARCore fuses it). Let `M_bldg_marker` be the known pose of the marker in the building frame (you measured with a tape and a compass, or from BIM). Then for any later ARCore pose `P_arcore` of any object:

```
P_building = M_bldg_marker o M_cam_marker^-1 o P_arcore
```

In code, precompute `T = M_bldg_marker.compose(M_cam_marker.inverse())` once when the marker is first seen, then every frame do `P_building = T.compose(P_arcore)`. For rendering waypoints, invert it: `P_arcore = T.inverse().compose(P_building)`.

**Accuracy.** Augmented Images gives sub-centimeter position and ~1° heading immediately after detection, because ARCore has both image-plane correspondence and its own VIO. Drift thereafter is ARCore's drift (a few cm per 10 m of walking under good conditions). Re-scanning a second marker mid-route lets you refresh `T` and cancel drift.

**Thesis fit: Best overall.** Zero backend, zero network, zero Google Cloud billing setup. You can print 5 A4 markers, tape them at doors, measure their building coordinates once, and the whole system works offline. Expect 3–4 days to a working prototype.

---

## 4. Azure Spatial Anchors: DO NOT USE

Azure Spatial Anchors was retired by Microsoft on **November 20, 2024** ([Microsoft lifecycle](https://learn.microsoft.com/en-us/lifecycle/products/azure-spatial-anchors)). There is no replacement service from Microsoft Mesh for developers to use as a cross-platform anchor store. Third-party alternatives exist (Multiset, Immersal, Niantic Lightship VPS) but all require cloud accounts, enterprise billing, or scanning the building first. None are worth integrating for a 1-month thesis.

---

## 5. Manual "Face-the-Door" Initialization — FALLBACK

**How it solves alignment.** The app shows: *"Stand at the red X on the floor, face the printed arrow on the wall, tap Confirm."* When the user taps, you freeze two things: the current `frame.getCamera().getPose()` (in ARCore session frame) and the declared "ground truth" building pose of that spot. Then the same `compose(inverse())` math gives you `T_building_from_arcore`.

```kotlin
val camPoseNow = frame.camera.pose  // ARCore session frame
// Known: at the red X the user is at building (x=2.5, z=8.0) facing +X (yaw=0)
val knownBuilding = Pose.makeTranslation(2.5f, 0f, 8.0f)
    .compose(Pose.makeRotation(0f, 1f, 0f, 0f)) // identity yaw
// Only take yaw from the camera — the phone is tilted/held at hip level, not useful for pitch/roll
val camYaw = extractYaw(camPoseNow)  // atan2 of forward vector's XZ components
val camYawOnly = Pose.makeTranslation(camPoseNow.tx(), 0f, camPoseNow.tz())
    .compose(Pose.makeRotation(0f, 1f, 0f, sin(camYaw/2))) // qw = cos(yaw/2)
val T = knownBuilding.compose(camYawOnly.inverse())
```

**Critical detail.** You can only trust the camera's *yaw*, not its pitch/roll — those reflect how the user is holding the phone, not "which way the user is facing". Extract yaw by taking the camera's forward vector `(0,0,-1)` transformed into world space, zeroing its Y component, and computing `atan2(-fx, -fz)`. Use only that yaw to build the rotation.

**Accuracy.** Entirely user-dependent. A user sloppy with "facing the door" gives you 10–20° yaw error. A user with a printed floor marker and a wall-mounted arrow can get within 3–5°, which is marginal but usable for corridor-scale navigation.

**Thesis fit: Good as a fallback + for your demo video.** Always include it because (a) it's 50 lines of code, (b) it works without any infrastructure when Cloud Anchors can't resolve and there's no marker in view, (c) it makes a great "here's my system degrading gracefully" slide in the defense.

---

## Opinionated Recommendation for a 1-Month Solo Thesis

**Primary: ARCore Augmented Images (Section 3a).** Print 4–6 markers, stick them at building chokepoints (entrance, each elevator, each wing intersection), measure their building-frame poses once with a tape measure. When the user launches the app, prompt "Scan a marker to start" — once seen, compute `T` and keep it. Re-scan opportunistically when any marker comes into view to refresh.

**Secondary: Manual face-the-door init (Section 5)** as a fallback UX when no marker is visible. Takes ~1 day to add.

**Optional stretch: Cloud Anchors (Section 1)** at two or three "golden" locations as a second demonstration of persistence across sessions — nice for the thesis defense but not required for the system to work. Budget 3 days including Google Cloud setup.

**Skip: Geospatial API (indoor), Azure Spatial Anchors.**
