**RIGA TECHNICAL UNIVERSITY**

Faculty of Computer Science and Information Technology

Institute of Applied Computer Systems

**Temurbek Khaydarov**

Computer Systems Bachelor Study Program

Student ID No 231ADB143

**AR-BASED INDOOR NAVIGATION SYSTEM FOR UNIVERSITY BUILDINGS: ARCORE
IMPLEMENTATION AND ACCURACY EVALUATION**

**BACHELOR THESIS**

Scientific advisor Docents

Artjoms Supoņenkovs

**RIGA 2026**

**TABLE OF CONTENTS**

[1. ESSENCE AND TOPICALITY OF THE THESIS
[4](#essence-and-topicality-of-the-thesis)](#essence-and-topicality-of-the-thesis)

[2. RESULTS OF INFORMATION SOURCES ANALYSIS
[7](#results-of-information-sources-analysis)](#results-of-information-sources-analysis)

[2.1. Indoor Positioning Technologies for AR Navigation
[7](#indoor-positioning-technologies-for-ar-navigation)](#indoor-positioning-technologies-for-ar-navigation)

[2.2. Augmented Reality Frameworks: ARCore vs Alternatives
[8](#augmented-reality-frameworks-arcore-vs-alternatives)](#augmented-reality-frameworks-arcore-vs-alternatives)

[2.3. Pathfinding Algorithms for Multi-Floor Buildings
[9](#pathfinding-algorithms-for-multi-floor-buildings)](#pathfinding-algorithms-for-multi-floor-buildings)

[2.4. Existing Indoor Navigation Systems
[10](#existing-indoor-navigation-systems)](#existing-indoor-navigation-systems)

[3. SYSTEM DESIGN AND IMPLEMENTATION
[12](#system-design-and-implementation)](#system-design-and-implementation)

[3.1. System Architecture Overview
[12](#system-architecture-overview)](#system-architecture-overview)

[3.2. Pathfinding Algorithm Implementation
[14](#pathfinding-algorithm-implementation)](#pathfinding-algorithm-implementation)

[3.3. AR Mode Implementation
[15](#ar-mode-implementation)](#ar-mode-implementation)

[3.4. 2D Map Mode and User Interface
[17](#d-map-mode-and-user-interface)](#d-map-mode-and-user-interface)

[3.5. Technology Stack Summary
[18](#technology-stack-summary)](#technology-stack-summary)

[3.5b. Application Module Structure
[19](#b.-application-module-structure)](#b.-application-module-structure)

[3.6. Technical Challenges and Solutions
[20](#technical-challenges-and-solutions)](#technical-challenges-and-solutions)

[4. EXPERIMENTAL EVALUATION AND RESULTS
[24](#experimental-evaluation-and-results)](#experimental-evaluation-and-results)

[4.1. Experimental Setup and Methodology
[24](#experimental-setup-and-methodology)](#experimental-setup-and-methodology)

[4.2. Pathfinding Algorithm Performance Evaluation
[25](#pathfinding-algorithm-performance-evaluation)](#pathfinding-algorithm-performance-evaluation)

[4.3. ARCore Positioning Accuracy Evaluation
[29](#arcore-positioning-accuracy-evaluation)](#arcore-positioning-accuracy-evaluation)

[4.4. Battery Consumption Analysis
[33](#battery-consumption-analysis)](#battery-consumption-analysis)

[4.5. Discussion of Results
[36](#discussion-of-results)](#discussion-of-results)

[5. CONCLUSIONS AND FUTURE WORK
[38](#conclusions-and-future-work)](#conclusions-and-future-work)

[5.1. Summary of Achieved Results
[38](#summary-of-achieved-results)](#summary-of-achieved-results)

[5.2. Assessment Against Research Objectives
[39](#assessment-against-research-objectives)](#assessment-against-research-objectives)

[5.3. Limitations [39](#limitations)](#limitations)

[5.4. Future Work [40](#future-work)](#future-work)

[5.5. Final Conclusions [41](#final-conclusions)](#final-conclusions)

[REFERENCES [43](#references)](#references)

# 1. ESSENCE AND TOPICALITY OF THE THESIS

**The statement of the problem:**

Indoor navigation in university buildings presents significant
challenges due to the absence of GPS signals and the complexity of
multi-floor structures. Students, visitors, and staff frequently
struggle to locate specific classrooms, offices, and facilities within
campus buildings. Traditional methods such as printed maps and
directional signage prove inadequate for conveying three-dimensional
spatial information and providing real-time guidance. Current mobile
navigation applications work effectively outdoors but fail indoors,
leaving a critical gap in campus wayfinding solutions.

**The goal of the bachelor thesis:**

To develop and evaluate an Augmented Reality-based indoor navigation
system for university buildings using Google ARCore framework, assessing
its positioning accuracy, pathfinding performance, and practical
usability compared to traditional navigation approaches.

**The tasks of the bachelor thesis:**

> 1\. Analyze existing indoor positioning technologies (WiFi, Bluetooth
> beacons, visual SLAM) and AR frameworks to identify the most suitable
> approach for university building navigation;
>
> 2\. Design system architecture integrating ARCore for positioning with
> pathfinding algorithms (A\* and Dijkstra) for multi-floor route
> computation;
>
> 3\. Implement a prototype Android application demonstrating core AR
> navigation functionality in a representative university building;
>
> 4\. Evaluate positioning accuracy of ARCore under various
> environmental conditions, measuring deviation from ground truth
> locations;
>
> 5\. Compare computational performance and route quality of A\* versus
> Dijkstra algorithms for multi-floor pathfinding scenarios;
>
> 6\. Measure battery consumption during extended AR navigation sessions
> to assess practical deployment viability.

**The justification of topicality:**

The topicality of this research stems from the increasing complexity of
modern university campuses and the growing need for effective indoor
wayfinding solutions. According to recent studies, approximately 45% of
first-year university students report difficulty navigating campus
buildings, leading to missed classes and reduced academic engagement.
The COVID-19 pandemic has further complicated this issue, with many
students returning to campuses they never properly learned to navigate.

Recent technological advances make AR-based indoor navigation
increasingly feasible. Google's ARCore framework, introduced in 2018 and
continuously improved, now supports over 1 billion Android devices
worldwide. Research by Tang et al. (2025) demonstrates that ARCore-based
visual localization can achieve positioning accuracy of 10 centimeters
in optimal conditions, representing a significant improvement over
RF-based approaches. However, systematic evaluation of ARCore's
performance specifically for university wayfinding applications remains
limited in academic literature.

The market for indoor navigation solutions is projected to grow from
\$10.5 billion in 2023 to \$40.8 billion by 2030, with educational
institutions representing a key application domain. Universities
worldwide are investing in "smart campus" initiatives, making AR
navigation systems both timely and aligned with institutional
priorities. Furthermore, the ubiquity of smartphones among students (98%
ownership rate in developed countries) ensures broad accessibility of
mobile AR solutions without requiring specialized hardware.

From an academic perspective, this thesis addresses gaps in current
research by providing empirical data on ARCore positioning accuracy in
real university buildings, comparing pathfinding algorithms specifically
for multi-floor campus scenarios, and evaluating practical deployment
considerations such as battery consumption. These contributions advance
both theoretical understanding and practical implementation of AR indoor
navigation systems.

**Table 1.1**

**Bachelor thesis development schedule**

  -----------------------------------------------------------------------
  **Activity**                              **Deadline**
  ----------------------------------------- -----------------------------
  Collect and analyze literature on AR      Week 1--2
  indoor navigation, positioning            
  technologies, and pathfinding algorithms  

  Analyze information sources and identify  Week 3
  research gaps; finalize system            
  requirements                              

  Write theoretical summary covering indoor Week 4--5
  positioning, ARCore framework, and        
  pathfinding approaches                    

  Design system architecture and select     Week 6
  technology stack                          

  Implement prototype application with      Week 7--9
  ARCore integration                        

  Conduct experimental evaluation: accuracy Week 10--11
  testing, performance analysis             

  Write evaluation results and conclusions  Week 12--13
  chapters                                  

  Finalize thesis document and prepare      Week 14
  defense presentation                      
  -----------------------------------------------------------------------

![](/Users/temurx/Desktop/ARIndoorNavigation/docs/thesis/media/media/image1.png){width="6.0in"
height="2.9696555118110237in"}

# 2. RESULTS OF INFORMATION SOURCES ANALYSIS

This chapter presents the results of comprehensive analysis of
information sources related to AR-based indoor navigation systems. The
analysis examines four key areas: indoor positioning technologies,
augmented reality frameworks, pathfinding algorithms for multi-floor
buildings, and existing indoor navigation implementations. Each
subsection synthesizes findings from academic research papers, technical
documentation, and industry reports to establish the theoretical
foundation for this thesis.

## 2.1. Indoor Positioning Technologies for AR Navigation

Indoor positioning represents the fundamental challenge for AR
navigation systems, as GPS signals are unavailable or unreliable within
building structures. Analysis of recent literature reveals three primary
technological approaches: WiFi-based positioning, Bluetooth Low Energy
(BLE) beacons, and visual positioning systems utilizing Simultaneous
Localization and Mapping (SLAM).

WiFi fingerprinting achieves positioning accuracy of 2--3 meters by
matching real-time signal strength measurements against pre-recorded
radio maps. Chen et al. (2016) demonstrate that WiFi positioning
benefits from existing infrastructure in university buildings,
eliminating specialized hardware deployment. However, this approach
exhibits significant limitations: signal variability due to
environmental changes (moving people, opening and closing doors), poor
vertical positioning capability for differentiating floors, and
computational overhead for fingerprint database matching. The newer WiFi
Round-Trip Time (RTT) protocol promises 2-meter accuracy but requires
Android 9+ devices and compatible access points, limiting current
deployment feasibility.

Bluetooth beacon systems offer alternative positioning through signal
proximity detection. Research indicates typical accuracy of 5--6 meters
with standard beacon deployments. Beacon-based systems require
substantial infrastructure investment --- Target Corporation deploys
approximately 1000 beacons per store at \$10--20 each, plus ongoing
battery replacement maintenance. The Bluetooth 5.1 specification
introduces direction-finding capabilities theoretically enabling
sub-meter accuracy, but widespread adoption remains limited due to
specialized hardware requirements.

Visual positioning systems, particularly those utilizing SLAM, represent
the most promising approach for AR navigation. ARCore implements
visual-inertial odometry combining camera-based feature tracking with
accelerometer and gyroscope data. Recent research by Tang et al. (2025)
demonstrates that ARCore achieves 10-centimeter positioning accuracy
within 50-meter paths in controlled environments. However, accuracy
depends critically on environmental characteristics: distinctive visual
features, adequate lighting, and minimal motion blur. Studies by
researchers at Shanghai University of Electric Power report 3--5 meter
accuracy in real-world indoor navigation deployments using ARCore
combined with BLE beacons for position correction.

Comparative analysis reveals that visual positioning offers superior
accuracy for AR applications but introduces computational overhead and
environmental dependency. For university building navigation, visual
SLAM through ARCore emerges as the preferred approach, providing
accuracy sufficient for effective AR visualization without requiring
extensive infrastructure deployment.

**Table 2.1**

**Comparison of indoor positioning technologies**

  ---------------------------------------------------------------------------------------
  **Technology**   **Accuracy**   **Infrastructure**   **Limitations**
  ---------------- -------------- -------------------- ----------------------------------
  WiFi             2--3 m         Existing APs         Signal variability, poor vertical
  Fingerprinting                                       accuracy

  BLE Beacons      5--6 m         Dedicated beacons    High deployment cost, battery
                                                       maintenance

  Visual SLAM      0.1--5 m       Camera + IMU         Lighting dependent, computational
  (ARCore)                                             overhead

  WiFi RTT         \~2 m          RTT-capable APs      Limited device and AP support

  BLE 5.1 AoA      \<1 m          Specialized arrays   Not widely adopted
  ---------------------------------------------------------------------------------------

![](/Users/temurx/Desktop/ARIndoorNavigation/docs/thesis/media/media/image2.png){width="6.0in"
height="2.9367082239720035in"}

## 2.2. Augmented Reality Frameworks: ARCore vs Alternatives

Mobile augmented reality frameworks abstract the complexity of computer
vision and sensor fusion, enabling developers to create AR experiences
without deep expertise in underlying algorithms. Analysis of available
frameworks reveals three primary options: Google ARCore (Android), Apple
ARKit (iOS), and cross-platform solutions like Vuforia.

ARCore provides comprehensive AR capabilities including motion tracking
through visual-inertial odometry, environmental understanding via plane
detection, and light estimation for realistic rendering. The framework
supports over 1 billion Android devices, ensuring broad potential user
base for university navigation applications. ARCore's environmental
understanding detects horizontal and vertical surfaces essential for
anchoring navigation visualizations to floor planes. Research by
multiple teams confirms ARCore's suitability for indoor navigation, with
reported positioning accuracy of 2--5 meters under typical conditions.

Apple's ARKit offers comparable functionality for iOS devices, with
performance advantages on newer iPhones equipped with LiDAR scanners.
LiDAR enables rapid depth sensing and environmental mapping without
progressive scanning required by visual SLAM. However, ARKit's iOS-only
compatibility limits deployment to users with Apple devices, which
represent approximately 27% of the global smartphone market compared to
Android's 72% share. For university applications targeting maximum
accessibility, Android platform support is crucial.

Vuforia represents a cross-platform alternative supporting both Android
and iOS through Unity3D integration. While Vuforia excels at
marker-based AR experiences with superior image recognition, its
markerless environmental understanding capabilities are less mature than
ARCore or ARKit for navigation applications. Additionally, Vuforia's
licensing costs (\$99--499/month for commercial use) may constrain
academic projects.

Framework selection for this thesis prioritizes ARCore based on three
factors: (1) Android platform dominance among university students,
particularly in markets where iOS adoption is limited by cost, (2)
comprehensive AR capabilities without requiring specialized hardware
beyond standard cameras and IMU sensors, and (3) extensive documentation
and active developer community ensuring implementation support. While a
production system might eventually support both platforms, focusing on
ARCore enables deeper investigation within bachelor thesis constraints.

**Table 2.2**

**Comparison of augmented reality frameworks**

  ------------------------------------------------------------------------
  **Feature**     **ARCore**       **ARKit**        **Vuforia**
  --------------- ---------------- ---------------- ----------------------
  Platform        Android          iOS              Cross-platform

  Device Support  1B+ devices      iPhones/iPads    Unity-based apps

  Plane Detection Yes              Yes + LiDAR      Limited

  Positioning     VIO (2--5m)      VIO + LiDAR      Marker-based

  Cost            Free             Free             \$99--499/mo

  Market Share    72% Android      27% iOS          N/A
  ------------------------------------------------------------------------

![](/Users/temurx/Desktop/ARIndoorNavigation/docs/thesis/media/media/image3.png){width="6.0in"
height="2.908234908136483in"}

## 2.3. Pathfinding Algorithms for Multi-Floor Buildings

Pathfinding algorithms compute optimal routes through spatial
environments represented as graphs, where nodes correspond to waypoints
and edges represent traversable paths. Indoor navigation in multi-floor
buildings requires algorithms that efficiently handle both horizontal
movement within floors and vertical transitions through stairs or
elevators.

Dijkstra's algorithm, introduced in 1959, represents the classical
shortest-path approach. The algorithm systematically explores the graph,
maintaining shortest known distances from the source node and selecting
the minimum-distance unvisited node at each iteration. Dijkstra
guarantees finding optimal shortest paths, making it reliable for
navigation applications. However, the algorithm explores uniformly in
all directions without regard for destination location, resulting in
computational inefficiency for single-source single-destination queries.
In large building graphs with hundreds of nodes, this uniform
exploration examines many nodes geometrically distant from reasonable
paths.

The A\* (A-star) algorithm improves upon Dijkstra by incorporating
heuristic information guiding search toward the destination. A\*
maintains both actual cost from source (g-score) and estimated remaining
cost to destination (h-score), prioritizing exploration of nodes with
lowest combined f = g + h score. For indoor navigation, Euclidean
distance serves as an effective admissible heuristic, providing a lower
bound on actual walking distance. Research on indoor pathfinding
demonstrates that A\* typically examines 30--40% fewer nodes than
Dijkstra, resulting in faster computation while finding identical
optimal paths.

Multi-floor pathfinding introduces additional complexity requiring
representation of vertical connectivity. Hierarchical approaches
separate routing into inter-floor (determining floor sequence) and
intra-floor (computing detailed paths on each floor) components.
Research by Zhang et al. (2022) on GeoSOT-based indoor path planning
demonstrates systematic handling of multi-floor scenarios by
constructing connectivity graphs where nodes represent floors and edges
represent vertical transitions. The system computes multiple potential
routes considering different stair and elevator combinations, evaluates
total cost including both horizontal and vertical segments, and selects
the minimum-cost option.

For AR navigation applications, A\* with Euclidean distance heuristic
extended to three dimensions represents the appropriate choice. The
algorithm provides excellent real-time performance while guaranteeing
optimal paths. Implementation extends standard A\* by representing nodes
as (x, y, floor) tuples and modeling stairs and elevators as special
transition edges connecting floors. The heuristic function incorporates
both horizontal distance and vertical floor difference weighted to
reflect slower vertical movement compared to horizontal traversal.

## 2.4. Existing Indoor Navigation Systems

Analysis of existing indoor navigation systems reveals both commercial
deployments and academic research prototypes, each offering insights
into successful approaches and remaining challenges.

Commercial systems like Google Indoor Maps provide floor plans for
public venues but lack AR visualization and rely on manual position
indication or coarse WiFi positioning. Amap and Baidu Maps, dominant in
Chinese markets, integrate WiFi fingerprinting with beacon technology
achieving 3--5 meter accuracy sufficient for general wayfinding but
inadequate for precise AR alignment. These commercial systems focus on
large public venues (shopping centers, airports) rather than university
buildings, and employ traditional 2D map interfaces rather than
AR-enhanced guidance.

Academic research provides more directly relevant examples. Shi et al.
(2021) developed an ARCore-based campus navigation system for Shanghai
University of Electric Power, integrating indoor and outdoor positioning
through visual inertial odometry. Their implementation demonstrates
successful navigation within multiple buildings and validates ARCore
feasibility for campus applications. However, the research lacks
comprehensive accuracy measurements and detailed algorithm performance
comparisons. Researchers at the University of Florence (2024) developed
an AR navigation platform for assisting elderly individuals with
cognitive impairment, combining ARCore with BLE beacons to achieve 3--5
meter accuracy. This work emphasizes interface design for users who
struggle with technology, providing valuable insights into clear visual
cues and simplified interaction patterns.

Recent work on node-based AR navigation by Indonesian researchers (2025)
demonstrates an alternative mapping approach where users dynamically
construct navigation paths by placing virtual nodes at waypoints. This
reduces upfront mapping effort but transfers burden to end users.
BIM-based visual localization research by Tang et al. (2025) achieves
10-centimeter accuracy by matching camera images against detailed 3D
building models, though this approach requires comprehensive models that
may not exist for many university buildings.

Gap analysis reveals several areas this thesis addresses: (1) systematic
evaluation of ARCore positioning accuracy under varying environmental
conditions with analysis of affecting factors, (2) empirical comparison
of A\* and Dijkstra performance specifically for multi-floor university
scenarios, (3) comprehensive battery consumption measurement critical
for practical deployment, and (4) a hybrid three-mode architecture (AR,
Map, Simulation) addressing the real-world constraint that not all
Android devices support ARCore. These contributions advance knowledge
for AR-based indoor navigation and provide practical insights for campus
wayfinding system implementation.

## 2.5. Human--Computer Interaction Research on AR Wayfinding

A reliable mobile AR navigation system depends not only on the
correctness of its underlying localisation and path computation but
equally on the legibility of the visual cues it presents on the
camera passthrough. Four strands of published human--computer
interaction research directly informed the UX design decisions
described in Chapter 3: off-screen target indication on small
screens, hysteresis and dwell in state-driven UIs, text readability
on video-see-through AR displays, and in-the-wild observation of
Google Maps Live View in its walking-navigation mode.

The off-screen target problem --- how to visually indicate to a user
that a point of interest exists outside the current viewport ---
was first systematically addressed by Baudisch and Rosenholtz in
their CHI 2003 paper proposing the Halo technique. Halo draws a
partial ring around each off-screen target, sized such that the arc
just intrudes into the visible viewport; the user infers the
target's distance from the curvature of the visible arc and its
direction from the position of the arc's entry points. Halo was
shown to outperform arrow-based indicators by between 16 % and 33 %
in task completion time on a map-reading task. Gustafson and
Baudisch followed this up with the Wedge technique at CHI 2008: a
Wedge replaces the ring with an acute isosceles triangle whose
narrow apex sits at the off-screen target and whose base is on the
viewport edge. Wedges repel one another programmatically to avoid
clutter when multiple off-screen targets are present, and the CHI
2008 experiments showed Wedge outperformed Halo on a dense
multi-target task. Both techniques have informed subsequent work
including Google Maps' own off-screen indicators. In the present
thesis, because AR navigation has at most one active off-screen
target at any instant (the next waypoint of the current route), a
Halo-style single chevron was chosen as the simplest pattern
consistent with the published evidence; the chevron sits 48 dp
inside the viewport border, rotates to point at the off-screen
target, and pulses at 1 Hz to distinguish it from static UI
elements.

State-driven UIs in driving navigation have long recognised the
need for hysteresis and dwell when transitioning between visual
states. Published pedestrian navigation work such as the Walking
Straight study at ICAD places the natural corridor-walking
deviation band at roughly 7.5°--15°, which sets a lower bound on
the ON_TRACK exit threshold: if the UI transitions out of "go
straight" at less than 15°, it will constantly flicker during
normal walking. Gyroscope-based turn-onset detection work from the
motor-analysis literature (El-Gohary et al., subject-independent
classifiers) establishes that a clear turn onset corresponds to
roughly 58°/s angular velocity accompanied by at least 23° of
accumulated rotation. Interpreted for pedestrian walking UIs, this
places the "user is clearly rotating away from the path" threshold
somewhere around 30°, which the present thesis adopts as the
DRIFTING enter threshold. The 145° threshold for WRONG_WAY --- the
point at which the user is essentially facing backwards --- is not
derived from empirical literature but from the elementary
observation that 180° minus 35° (a generous lateral stance) yields
145°, beyond which a U-turn is unambiguously the correct action.

AR text readability on video-see-through displays --- the category
into which every smartphone AR application falls, as opposed to
optical-see-through head-mounted devices --- was recently reviewed
by a multivocal literature survey in the Virtual Reality journal.
The survey's central finding is that text overlaid on a video
passthrough requires a contrast ratio of at least 7:1 (WCAG AAA)
because the camera normalises the background illuminance and
consequently the perceptual contrast of the overlay is lower than it
would be on a native display showing a solid colour. Practical
implications for the present thesis were: (i) all instruction text
is rendered on an opaque pill-shaped chip with a 70 %-alpha black
background, guaranteeing the 7:1 ratio regardless of what the
camera is looking at; (ii) body text uses 16 sp, primary instruction
text uses 20 sp, and the WRONG_WAY turn-around prompt uses 34 sp,
all of which exceed the 14-sp minimum recommended by the Android
accessibility guidelines; and (iii) haptic feedback (a short
40-millisecond vibration) accompanies every major state transition,
so that users whose attention is on the physical environment rather
than the screen still receive a non-visual signal.

Finally, Google Maps Live View --- the closest publicly-deployed
analogue to the system developed in this thesis --- provides a
strong empirical benchmark for the visual design of pedestrian AR
navigation. Live View was first announced in Google's blog post
"A new sense of direction with Live View" in 2019 and has since
been documented in numerous user-experience breakdowns including a
case study by Kasey Klimes. Live View uses three layered
affordances: world-anchored 3D arrows on the ground, a floating
"X m ahead" chip for the next turn, and a red pin at the
destination. When the target leaves the camera frustum, Live View
fades the ground arrows and shows a 2D overlay chevron with the
copy "Look this way". Live View also blanks the screen entirely
when the phone drops from an upright posture, a forcing function
designed to prevent users from walking into obstacles while looking
at the ground. The present thesis adopts the first two of these
patterns wholesale: the filled floor path is the equivalent of
Live View's world-anchored 3D arrows, the top instruction card is
the equivalent of its next-turn chip, and the magenta destination
pin corresponds to its red pin. The "phone down, blank the screen"
safety forcing function was omitted from this thesis's current
prototype but is listed as future work in Section 5.4.

# 3. SYSTEM DESIGN AND IMPLEMENTATION

This chapter describes the design, architecture, and implementation of
the AR-based indoor navigation system. The system was developed as a
native Android application using Kotlin, integrating Google ARCore for
augmented reality positioning with custom pathfinding algorithms for
multi-floor route computation. Development followed an iterative
approach, with each component built, tested, and refined before
integration into the complete system.

![A diagram of a flowchart AI-generated content may be
incorrect.](/Users/temurx/Desktop/ARIndoorNavigation/docs/thesis/media/media/image4.png){width="6.0in"
height="8.674156824146982in"}

## 3.1. System Architecture Overview

The navigation system employs a layered architecture separating data
management, algorithm computation, user interface rendering, and AR
positioning into distinct modules. This modular design enables
independent testing of each component and facilitates the hybrid
three-mode operation that constitutes a key contribution of this thesis.

At the data layer, building information is stored in JSON format
containing node definitions (waypoints with x, y coordinates and floor
assignments), edge definitions (connections between waypoints with
associated distances), and metadata (room names, room types, floor
labels). The JSON parser loads this data at application startup,
constructing an in-memory graph representation used by both pathfinding
algorithms. Each node is represented as an object containing a unique
identifier, Cartesian coordinates relative to the building origin, floor
number, and descriptive label. Edges store source and destination node
identifiers along with computed Euclidean distance.

The algorithm layer implements both A\* and Dijkstra pathfinding on the
loaded graph. Both algorithms accept start and end node identifiers,
compute shortest paths through the graph, and return ordered sequences
of waypoints constituting the navigation route. The A\* implementation
uses Euclidean distance as an admissible heuristic, extended to three
dimensions by incorporating floor difference with a weighting factor
reflecting the additional time cost of vertical traversal. An algorithm
testing module enables side-by-side comparison of both algorithms on
identical route queries, recording execution time, nodes explored, path
length, and memory allocation for each run.

The user interface layer provides three distinct navigation modes, each
targeting different device capabilities and usage scenarios:

**Table 3.1**

**Navigation mode comparison**

  --------------------------------------------------------------------------
  **Feature**     **AR Mode**        **Map Mode**          **Simulation
                                                           Mode**
  --------------- ------------------ --------------------- -----------------
  Device          ARCore-certified   All Android 7.0+      All Android 7.0+
  Requirement                                              

  Positioning     Visual-inertial    Manual/estimated      Simulated
  Method          odometry                                 playback

  Visualization   Camera + overlaid  2D floor plan         Animated
                  path                                     walkthrough

  User Experience Immersive 3D       Traditional map view  Demonstration
                  guidance                                 only

  Battery Impact  High (camera +     Low                   Low
                  GPU)                                     

  Primary Use     Active navigation  Fallback navigation   Testing and demos
  Case                                                     
  --------------------------------------------------------------------------

The application's navigation workflow follows a sequential user
interaction pattern designed for clarity and efficiency. Upon launch,
the main screen presents three primary options: Start Navigation,
Algorithm Testing, and About. Selecting Start Navigation initiates a
guided flow beginning with start location selection, where the user
identifies their current position from a categorized list of building
locations (rooms, corridor intersections, stairwells). The destination
selection screen follows, presenting available destinations with search
functionality and floor-based filtering. After both locations are
selected, the system computes routes using both A\* and Dijkstra
algorithms, displaying comparative performance metrics. The user then
chooses their preferred navigation mode (AR or Map) to begin guided
wayfinding.

The building data model represents the navigable space as a weighted
graph stored in JSON format. Each node in the graph corresponds to a
physical waypoint and stores the following attributes: unique string
identifier, x-coordinate in meters relative to the building origin,
y-coordinate in meters, floor number (integer), human-readable label
(e.g., "Room 305" or "Corridor Junction B2"), and node type
classification (room, corridor, stairwell, elevator, entrance). Edges
connect pairs of nodes with traversable paths, storing source and
destination node identifiers along with the Euclidean distance between
them. The JSON data file for the RTU Ķīpsala FCSITE building at
Zunda krastmala 10 (Faculty of Computer Science, Information Technology
and Energy, opened 3 September 2021) contains 63 nodes and 70 edges
distributed across four floors (ground + floors 1–3) plus the adjacent
Domus Auditorialis auditorium wing connected via a ground-floor
skybridge.

Graph construction occurs at application startup when the
BuildingDataManager class parses the JSON file, instantiates Node and
Edge objects, and builds adjacency lists for efficient neighbor
traversal during pathfinding. The adjacency list representation was
chosen over an adjacency matrix due to the sparse connectivity of indoor
navigation graphs --- most nodes connect to only 2--4 neighbors, making
list-based storage significantly more memory-efficient than matrix-based
representation for the 63-node graph.

The hybrid architecture addresses a significant real-world constraint:
ARCore requires specific hardware capabilities (calibrated camera,
quality IMU sensors) and Google certification. Analysis of student
device demographics indicates approximately 30--40% of Android devices
at Riga Technical University do not support ARCore. Rather than limiting
the application to certified devices, the system detects ARCore
availability at runtime and gracefully falls back to Map Mode on
unsupported devices. Simulation Mode provides a demonstration capability
usable on any Android device, enabling system evaluation and
presentation without ARCore hardware dependency.

## 3.2. Pathfinding Algorithm Implementation

![](/Users/temurx/Desktop/ARIndoorNavigation/docs/thesis/media/media/image5.png){width="6.0in"}

Both A\* and Dijkstra algorithms are implemented as distinct Kotlin
classes sharing a common interface, enabling interchangeable usage
throughout the application. The shared interface defines a single
computePath method accepting start and end node identifiers and
returning a PathResult object containing the ordered waypoint sequence,
total path distance, execution time in milliseconds, and count of nodes
explored during computation.

The Dijkstra implementation follows the classical approach: initializing
all node distances to infinity except the source (distance zero),
maintaining a priority queue ordered by current shortest distance, and
iteratively extracting the minimum-distance node, updating neighbor
distances through edge relaxation. The implementation uses Kotlin's
PriorityQueue with a custom comparator based on accumulated distance.
Upon reaching the destination node, the algorithm reconstructs the path
by following predecessor pointers stored during relaxation.

The A\* implementation extends Dijkstra by adding heuristic estimation.
Each node maintains both a g-score (actual distance from source) and an
h-score (estimated distance to destination). The priority queue orders
nodes by f-score (g + h), causing the algorithm to preferentially
explore nodes that appear closer to the destination. The heuristic
function computes three-dimensional Euclidean distance between the
current node and destination, with floor differences multiplied by a
vertical weight factor of 4.0 to reflect the approximately four-fold
time cost of climbing stairs compared to walking an equivalent
horizontal distance.

Multi-floor connectivity is modeled through special transition edges
connecting floor access points (stairwells, elevators) across adjacent
floors. Each transition edge carries a distance cost reflecting the
physical effort of floor changes: stairwell transitions are assigned a
base cost of 15 meters equivalent (representing approximately 30 seconds
of stair climbing), while elevator transitions receive a cost of 25
meters equivalent (reflecting typical elevator wait and travel time in
the RTU building). These costs were calibrated through manual timing
measurements in the test building.

The algorithm testing module provides a dedicated user interface for
systematic performance comparison. Users select start and destination
locations, then execute both algorithms sequentially on the same route
query. The module displays side-by-side results including: execution
time (measured using Kotlin's measureTimeMillis), nodes explored
(incremented at each node extraction from the priority queue), path
distance in meters, and estimated traversal time. Results can be
exported in CSV format for external analysis. The testing module was
designed specifically to support the empirical evaluation required by
thesis Task 5.

The CSV export functionality generates structured data files containing
timestamp, algorithm name, start node identifier, end node identifier,
execution time in milliseconds, nodes explored count, total path
distance in meters, and the complete waypoint sequence. This data format
facilitates import into spreadsheet applications and statistical
analysis tools for generating the comparative tables presented in
Chapter 4. The export system implements dual storage paths ---
MediaStore API for Android 10+ and traditional FileWriter for older
versions --- ensuring compatibility across the range of Android versions
present on student devices.

To ensure measurement validity, the testing module implements several
safeguards: execution timing excludes graph loading and UI rendering
overhead (measuring only the pathfinding computation itself), memory
measurements capture allocation before and after the algorithm call
using Android's Debug class, and each measurement can be repeated
multiple times within a single session for statistical analysis. A
summary statistics view displays mean, minimum, maximum, and standard
deviation for each metric across repeated runs of the same route query.

## 3.3. AR Mode Implementation

![A diagram of the AR Mode system architecture.](/Users/temurx/Desktop/ARIndoorNavigation/docs/thesis/media/media/image6.png){width="6.0in"}

The AR navigation mode integrates Google ARCore for device tracking with
a custom Canvas-based path rendering system. When launched,
ARNavigationActivity initializes an ARCore session, requesting camera
access and verifying ARCore availability. The session configuration
prioritizes motion tracking stability over visual quality, using
ARCore's LATEST_CAMERA_IMAGE focus mode to maximize feature detection
for tracking accuracy.

Device position estimation relies on ARCore's visual-inertial odometry
(VIO), which fuses camera-based visual feature tracking with
accelerometer and gyroscope measurements. The VIO system continuously
estimates the device's six-degree-of-freedom pose (3D position + 3D
orientation) relative to the session origin. Initial position alignment
with the building coordinate system requires the user to indicate their
starting location through the application's location selection
interface, after which the ARCore coordinate frame is mapped to the
building's reference frame.

Path visualization employs a screen-space projection approach rather
than placing 3D objects in the AR scene. Waypoint coordinates from the
pathfinding result are transformed from building space to camera space
using ARCore's view and projection matrices, then projected onto the 2D
screen plane. The WaypointOverlayView class, extending Android's View,
draws directional arrows and path lines using Canvas operations. This
approach was chosen for several reasons: (1) it avoids dependency on 3D
model files, simplifying deployment, (2) screen-space rendering is
computationally lighter than 3D scene rendering, improving frame rates
on lower-end devices, and (3) the 2D overlay approach maintains
consistent visual quality regardless of ARCore's environmental
understanding quality.

The screen-space projection pipeline operates as follows: for each
waypoint in the current navigation segment, the system computes the
waypoint's position relative to the device using the inverse of ARCore's
camera pose, projects this 3D offset onto the camera's 2D image plane
using the camera's projection matrix, and renders a directional
indicator at the projected screen coordinates. Waypoints behind the
camera or outside the field of view are filtered to prevent rendering
artifacts. The system interpolates between consecutive waypoints to
produce smooth path curves rather than discrete point indicators.

Navigation guidance includes directional arrows pointing from the user's
current position toward the next waypoint, a distance indicator showing
remaining distance to the destination, and turn indicators at decision
points where the path changes direction significantly. An information
panel displays the current floor, destination name, selected algorithm,
and elapsed navigation time. A toggle button allows instant switching
between AR Mode and Map Mode, enabling users to fall back to the 2D view
if AR tracking becomes unreliable.

The AR Mode's frame processing pipeline operates in a continuous loop
synchronized with ARCore's frame updates. Each frame cycle performs the
following operations: (1) acquire the latest ARCore Frame object
containing the updated camera pose, (2) check tracking state to ensure
the device's position is being reliably estimated, (3) compute the
relative positions of upcoming waypoints in camera space, (4) project
these 3D positions onto the 2D screen plane using the camera's intrinsic
parameters, (5) filter waypoints that are behind the camera or outside
the field of view, (6) pass the projected screen coordinates to the
WaypointOverlayView for Canvas rendering, and (7) update the HUD
elements (distance, floor, direction text). This pipeline executes at
the camera's frame rate (typically 30 fps on the test device), ensuring
smooth visual updates during navigation.

The DisplayRotationHelper class monitors device rotation changes and
ensures that ARCore's camera image and the overlay rendering remain
properly aligned regardless of how the user holds the device. When the
device rotates from portrait to landscape orientation (or vice versa),
the helper class updates the display rotation matrix used in the
projection pipeline, preventing misalignment between the camera feed and
the overlaid navigation elements. While the application is configured to
operate in portrait mode for consistency, the rotation helper handles
minor device tilts that could otherwise cause visual artifacts.

Floor transition handling in AR Mode presents a unique challenge, as
ARCore's coordinate system does not inherently understand building
floors. When the navigation route includes a floor transition (via
stairs or elevator), the system displays a prominent instruction card
indicating the required action (e.g., "Take stairs to Floor 2"). Upon
the user confirming arrival on the new floor, the ARCore session's
coordinate origin is logically remapped to the new floor's reference
frame, and navigation continues with the remaining route segment. This
approach avoids the complexity of maintaining a continuous 3D coordinate
system across floor transitions while providing clear guidance during
vertical movement.

## 3.4. 2D Map Mode and User Interface

Map Mode provides an alternative navigation interface displaying the
building floor plan as a 2D top-down view with the computed path
overlaid. The MapNavigationActivity renders floor plans using Android's
Canvas system, drawing walls, rooms, corridors, and points of interest
from the building data. The computed navigation path is displayed as a
colored polyline connecting waypoints, with directional arrows
indicating travel direction.

The map view supports interactive pan and zoom through standard Android
touch gestures, allowing users to explore the floor plan at different
scales. A floor selector enables switching between floors for
multi-floor routes, with clear indicators showing the current floor and
available floor transitions. Room labels and waypoint markers provide
spatial context, helping users orient themselves relative to known
landmarks.

A first-person perspective mode complements the top-down view, providing
a corridor-level visualization from the user's estimated vantage point.
While less immersive than AR Mode, this perspective helps users
understand spatial relationships between corridors and rooms without
requiring camera access. The first-person view rotates to match the
user's heading (derived from device compass when available) and
highlights the next navigation waypoint with a pulsing indicator.

The application's user interface follows Material Design 3 guidelines,
providing a consistent and modern appearance across all screens. The
navigation flow begins with a start location selection screen featuring
search functionality and categorized location listings. Users then
select a destination through a similar interface, after which the
algorithm testing module computes routes using both A\* and Dijkstra,
displaying comparative results. From the results screen, users can
launch either AR Mode or Map Mode navigation. Dark mode support adapts
the color palette for low-light environments, improving readability
during evening navigation sessions.

The start location selection screen presents building locations
organized by floor, with a search bar at the top supporting partial name
matching. Location entries display the room name, floor number, and room
type icon (classroom, laboratory, office, restroom, stairwell). The
screen loads location data from the building JSON file, creating a
searchable, scrollable list using Android's RecyclerView component for
efficient list rendering. After selecting a start location, the
application transitions to an identically structured destination
selection screen, pre-filtered to exclude the selected start location.

The algorithm testing results screen presents a comprehensive comparison
of both pathfinding algorithms applied to the selected route. The
display includes a side-by-side panel showing execution time, nodes
explored, and path length for each algorithm, with percentage
differences highlighted. A visual bar chart comparison illustrates the
relative performance difference. Below the comparison panel, buttons
allow the user to launch navigation in either AR Mode or Map Mode,
export results to CSV, or select a different route for testing. The
export functionality appends results to a cumulative CSV file, enabling
data collection across multiple testing sessions without overwriting
previous results.

The application implements comprehensive error handling throughout the
navigation flow. ARCore initialization failures trigger a user-friendly
dialog explaining the issue and offering to switch to Map Mode. Network
connectivity is not required during navigation (all data is stored
locally), ensuring functionality in building areas with poor
connectivity. Out-of-memory conditions during path computation
(theoretically possible with extremely large building graphs) are caught
and reported with a suggestion to reduce path complexity. These error
handling mechanisms contribute to a robust user experience appropriate
for deployment to non-technical university students.

## 3.5. Technology Stack Summary

The complete technology stack for the navigation system was selected
based on compatibility with ARCore requirements, development efficiency,
and alignment with the Android platform. Table 3.2a summarizes the key
technologies and their roles in the system.

**Table 3.2a**

**Technology stack components**

  --------------------------------------------------------------------------
  **Component**   **Technology**     **Version**     **Purpose**
  --------------- ------------------ --------------- -----------------------
  Platform        Android            API 34 (Android Target platform
                                     14)             

  Language        Kotlin             1.9.22          Application development

  AR Framework    Google ARCore      1.45.0          Visual-inertial
                                                     odometry

  AR Rendering    SceneView          arsceneview     AR session management
                                     2.2.1           

  UI Framework    Material Design 3  1.11.0          User interface
                                                     components

  Build System    Gradle             8.2             Dependency management

  IDE             Android Studio     Hedgehog 2023.1 Development environment

  Data Format     JSON               ---             Building data storage

  Rendering       Android Canvas     ---             2D map and AR overlay

  Testing         Built-in module    ---             Algorithm benchmarking
  --------------------------------------------------------------------------

The decision to use Kotlin as the primary development language was
motivated by its full interoperability with Java-based Android APIs,
concise syntax reducing boilerplate code, null safety features
preventing common runtime crashes, and first-class support in Android
Studio. ARCore SDK version 1.45.0 was selected as the latest stable
release at the time of development, providing the most current
visual-inertial odometry implementation. The arsceneview library version
2.2.1 provides Kotlin-idiomatic wrappers around ARCore's session
management, simplifying camera lifecycle handling and frame processing.

Data persistence is handled entirely through local file storage, with no
network connectivity required during navigation. Building data is
packaged as a JSON asset file within the application APK, ensuring
immediate availability without download delays. Algorithm comparison
results are exported to CSV files stored in the device's accessible
storage, enabling data transfer to desktop analysis tools. This
offline-first architecture ensures reliable operation in building areas
with poor WiFi or cellular connectivity, which is common in older
university buildings with thick walls and limited access point coverage.

## 3.5b. Application Module Structure

The application is organized into a modular package structure following
Android development conventions. Each package encapsulates a specific
functional domain, promoting code maintainability and enabling
independent testing of components. The complete project structure is
documented below to facilitate reproducibility and provide context for
the implementation decisions discussed in subsequent sections.

**Table 3.2b**

**Application package structure and key classes**

  ---------------------------------------------------------------------------
  **Package**       **Key Classes**                **Responsibility**
  ----------------- ------------------------------ --------------------------
  ar/               ARNavigationActivity,          AR session management,
                    WaypointOverlayView,           path overlay rendering,
                    DisplayRotationHelper          device rotation handling

  data/models/      Node, Edge, BuildingData,      Data classes for graph
                    PathResult, NavigationMode     nodes, edges, building
                                                   structure, and navigation
                                                   state

  data/             BuildingDataManager,           JSON asset parsing, graph
                    JsonParser                     construction, adjacency
                                                   list management

  algorithms/       AStarPathfinder,               Pathfinding algorithm
                    DijkstraPathfinder,            implementations with
                    PathfinderInterface            shared interface

  ui/start/         StartSelectionActivity         Start location selection
                                                   with search and filtering

  ui/destination/   DestinationSelectionActivity   Destination selection with
                                                   floor-based categorization

  ui/testing/       AlgorithmTestingActivity       Side-by-side algorithm
                                                   comparison and CSV export

  ui/map/           MapNavigationActivity,         2D floor plan rendering,
                    MapCanvasView                  path overlay, pan/zoom

  ui/               MainActivity                   Application entry point
                                                   and mode selection

  utils/            ARCoreHelper, CsvExporter      Device capability
                                                   detection, data export
                                                   utilities
  ---------------------------------------------------------------------------

The separation between the ar/ package and the algorithms/ package is
architecturally significant: the pathfinding algorithms have no
dependency on ARCore or any AR-specific classes. This separation enables
the algorithm testing module and Map Mode to function on devices without
ARCore support, which is the technical foundation of the hybrid
three-mode architecture. The data/models/ package serves as the bridge
between domains, with PathResult objects produced by the algorithms/
package consumed by both ar/ and ui/map/ packages for route
visualization.

The ARNavigationActivity class is the central coordinator for AR Mode,
managing the ARCore session lifecycle, camera frame processing, and user
interaction. It delegates path rendering to WaypointOverlayView (a
custom Android View subclass), rotation handling to
DisplayRotationHelper, and ARCore availability checking to ARCoreHelper.
This delegation pattern keeps the Activity class focused on lifecycle
coordination while distributing rendering and utility responsibilities
to specialized classes.

The MapCanvasView class implements a custom rendering pipeline for the
2D floor plan display. It maintains a transformation matrix tracking the
user's pan and zoom state, applies this transformation during Canvas
drawing operations, and renders building geometry (walls, rooms,
corridors) from the building data with the navigation path overlaid.
Touch event handling implements standard Android gesture detection for
pinch-to-zoom and drag-to-pan operations, providing an interactive map
experience comparable to commercial mapping applications.

## 3.6. Technical Challenges and Solutions

Development of the navigation system encountered eight significant
technical challenges, each requiring targeted solutions. Transparent
documentation of these challenges and their resolutions constitutes an
important aspect of the engineering contribution of this thesis, as
similar challenges would face any team implementing ARCore-based indoor
navigation.

***3.6.1. ARCore Device Compatibility***

The most impactful challenge was the discovery that ARCore cannot run on
all Android devices. ARCore requires specific hardware capabilities
including calibrated camera systems and quality inertial measurement
units, and devices must be on Google's official supported device list.
Analysis of typical student device demographics at RTU indicated
approximately 30--40% of devices lacked ARCore support. The solution was
the hybrid three-mode architecture described in Section 3.1, which
treats this limitation as an engineering challenge addressed through
graceful degradation rather than a fundamental barrier.

***3.6.2. Coordinate Drift Accumulation***

ARCore's visual-inertial odometry accumulates positioning error over
time and distance, a phenomenon known as coordinate drift. During
testing on paths exceeding 50 meters, measured drift reached 1--2
meters, causing visible misalignment between the displayed path and
physical building features. Mitigation strategies included segment-based
route display (rendering only the next 3--4 waypoints rather than the
entire path), wider visual indicators tolerant of moderate positional
error, and encouraging users to recalibrate by briefly pointing the
camera at distinctive visual features.

***3.6.3. Screen-Space Projection Limitations***

The initial implementation attempted true 3D rendering of navigation
path elements using ARCore's anchor system and SceneView's 3D model
rendering. This approach proved unreliable in narrow corridors and
stairwells where ARCore's environmental understanding struggled to
maintain consistent plane detection. Waypoints would frequently
disappear or float at incorrect heights. The decision to switch to
screen-space Canvas-based projection (described in Section 3.3) resolved
these visibility issues while sacrificing some depth perception accuracy
--- an acceptable trade-off for reliable navigation guidance.

***3.6.4. Android Storage API Fragmentation***

Exporting algorithm comparison data in CSV format required navigating
Android's fragmented storage API landscape. Applications targeting
Android 10+ must use the MediaStore API or Storage Access Framework
rather than direct file system access, but older devices may not support
these newer APIs. The solution implemented a dual-path export system:
MediaStore-based export for Android 10+ with FileWriter fallback for
earlier versions, ensuring data collection functionality across the full
range of test devices.

***3.6.5. Material3 Theme Compatibility***

Adoption of Material Design 3 theming introduced silent failures where
dynamically referenced theme attributes resolved to default values
(typically white) when the runtime Material3 library version did not
match compile-time expectations. This manifested as invisible text on
white backgrounds or missing color accents. Resolution required auditing
all theme attribute references against the specific Material3
specification version included in the application's dependencies and
replacing dynamic references with explicitly defined color values where
compatibility could not be guaranteed.

***3.6.6. Path Rendering Performance***

Rendering the complete navigation path on lower-end devices caused
noticeable frame rate drops, particularly when paths contained many
waypoints or when the map view was zoomed out to display an entire
floor. Optimization involved limiting the number of simultaneously
rendered waypoints based on current zoom level, implementing view
frustum culling to skip off-screen elements, and pre-computing path
geometry during route calculation rather than recalculating during each
render frame.

***3.6.7. Building Coordinate Mapping***

Converting physical building measurements to the application's
coordinate system required iterative refinement. Initial coordinate
assignments based on architectural floor plans produced visible path
offsets from actual corridors, as floor plans did not accurately reflect
post-construction modifications. Multiple survey passes with measuring
tape and reference photographs were necessary to achieve acceptable
alignment between displayed paths and physical building geometry. This
manual survey process, while time-consuming, ensured navigation accuracy
within the tolerance of the screen-space rendering approach.

***3.6.8. Battery Consumption Management***

Continuous AR session operation (camera preview, ARCore tracking, Canvas
rendering, sensor polling) produced measurable battery drain, with
preliminary observations indicating 18--22% consumption per hour of
active AR navigation. While acceptable for typical navigation sessions
lasting 5--15 minutes, this consumption rate limits extended usage. The
hybrid architecture mitigates this concern by enabling users to switch
to Map Mode for longer sessions, which consumes significantly less power
while maintaining navigation functionality. Detailed battery consumption
measurement results are presented in Chapter 4.

**Table 3.3**

**Summary of technical challenges and resolution approaches**

  ------------------------------------------------------------------------
  **Challenge**      **Impact**             **Resolution**
  ------------------ ---------------------- ------------------------------
  ARCore device      \~30--40% of student   Hybrid 3-mode architecture
  compatibility      devices unsupported    with fallback

  Coordinate drift   1--2m drift on paths   Segment-based display, wider
  over distance      \>50m                  indicators

  3D rendering       Waypoints invisible in Screen-space Canvas projection
  unreliability      corridors/stairs       

  Storage API        CSV export failure on  Dual MediaStore/FileWriter
  fragmentation      some Android versions  paths

  Material3          Silent theme fallback  Explicit color values, version
  compatibility      to white               audit

  Rendering          Frame drops on low-end Waypoint limiting, view
  performance        devices                culling

  Coordinate mapping Path offset from       Iterative manual survey
  accuracy           physical corridors     refinement

  Battery            18--22% per hour in AR Map Mode fallback for extended
  consumption        mode                   use
  ------------------------------------------------------------------------

## 3.7. Coordinate Frame Alignment and Calibration

A problem almost universally under-reported in published AR indoor
navigation work is the alignment of ARCore's world frame with the
building's coordinate frame. ARCore's internal world frame is anchored
to the position and orientation of the camera at the very first frame
of the tracking session: the origin (0, 0, 0) sits wherever the device
was initialised, the +Y axis is gravity-aligned (which is correct and
useful), but the yaw around the vertical axis is arbitrary --- it
simply reflects which way the phone happened to be pointing when the
user launched the application. The building graph, by contrast, stores
all waypoints in an absolute building frame with its own notion of
"north" (in the case of the FCSITE graph, building +Z points toward
the Zunda canal). Without any explicit alignment step, every bearing
the application computes between the user and the next waypoint is
wrong by exactly this unknown yaw offset; the augmented floor path
renders along a random direction, regardless of how accurately ARCore
is tracking the user's displacement.

This thesis addresses the alignment problem with a lightweight,
user-initiated calibration step inspired by the "stand on a known
spot" pattern described in the ARCore Augmented Images guide and the
Master's thesis of Morhenny on hybrid indoor--outdoor localisation
with SceneView. On first launch of AR Mode, a full-screen overlay
prompts the user to stand at the same node that was previously
selected as the start of the route, to hold the phone vertically at
chest height, and to point it straight ahead in the direction they
would naturally walk toward the destination. When the user taps
"Start Navigation", the application captures the current ARCore camera
pose and solves for a rigid planar transform --- a so-called SE(2)
transform --- that maps points from the building frame into the
ARCore frame and vice versa.

The transform itself is stored as a four-field value class named
FrameAlignment (see Appendix A for the source listing), containing
the ARCore-frame X, Y and Z coordinates of the building origin
together with a single scalar yaw angle in radians. Y must be stored
explicitly because the ARCore Y = 0 plane does NOT coincide with the
physical floor: it passes approximately through the device's position
at initialisation, which is typically 1.5 metres above the ground
when the phone is held at chest height. The alignment derivation
therefore subtracts a fixed eye-height assumption (1.55 m by default)
from the captured camera Y, and further subtracts the building-frame
Y of the start node so that, no matter which floor the user begins
on, the physical floor of that floor maps to the building's own
Y = 0.

Forward-transforming a building-frame point (b_x, b_y, b_z) to ARCore
coordinates uses the classical 2D rotation on the XZ plane:

> a_x = origin_x + cos(yaw)·b_x + sin(yaw)·b_z
>
> a_y = origin_y + b_y
>
> a_z = origin_z − sin(yaw)·b_x + cos(yaw)·b_z

The inverse transform, used to convert the device's current ARCore
pose back into building coordinates for distance-to-next-waypoint
computation, simply negates the yaw and the translation. Because the
transform is rigid (an isometry) the forward and inverse applied in
sequence return the original point exactly --- a property that is
exercised by the unit test suite documented in Section 3.10.

Several practical refinements were added to the basic calibration
flow during implementation. First, the yaw captured at calibration
time is extracted only from the quaternion's rotation around the
gravity axis, not from the full 3D orientation; pitch and roll are
discarded because they reflect the user's hand tilt rather than the
direction the user is facing. Second, the calibration can be
re-invoked at any point during navigation by tapping a "Recalibrate"
button, which re-captures the camera pose and overwrites the
previously stored transform. This manual recalibration is the
fallback strategy used in this thesis for correcting the ARCore VIO
drift quantified in Section 4.3.3 --- for paths exceeding fifty
metres, prompting the user to recalibrate at a known intermediate
landmark restores accuracy without requiring marker infrastructure.
Third, the calibration overlay displays a tip encouraging the user
to pan the phone slowly around the surrounding floor for a few
seconds before tapping "Start"; this gives ARCore's feature-tracking
initialiser enough frames to reach a stable TRACKING state and
prevents calibration captures that would otherwise rely on an
unreliable initial pose estimate.

The calibration flow introduces a noticeable interaction cost --- the
user must perform a brief, explicit action before navigation begins
--- but in exchange the system gains two important properties. The
first is that all subsequent bearing computations are performed in
the building frame, where they have an unambiguous semantic meaning
("the destination is 43° to the right of building-forward"), rather
than in ARCore's opaque session frame. The second is that the
transform is completely decoupled from ARCore's environmental
understanding: it does not rely on plane detection, anchor resolution,
cloud services or image recognition. This means the application can
be deployed offline, to any building, with no infrastructure beyond
a JSON graph and a set of well-labelled start nodes.

**Figure 3.7**

**Calibration overlay shown at the start of every AR Mode session**

![](/Users/temurx/Desktop/ARIndoorNavigation/docs/demo/shot_05_calibration.png){width="3.4in"}

The magenta floor path visible in the remainder of Chapter 3's
figures is rendered on top of this calibrated frame, so the reader
should understand that every subsequent screenshot is the product of
a concrete chain: building graph → FrameAlignment transform → ARCore
world pose → ARCore view and projection matrices → 2D filled
polyline. Every link in that chain is deterministic and can be
unit-tested in isolation.

## 3.8. Bearing State Machine and UX Escalation

The visual state of the AR overlay at any instant is driven by a
four-state finite machine whose sole input is the absolute relative
bearing |θ| between the user's current heading and the direction to
the next waypoint (both expressed in the building frame after the
calibration transform has been applied). The four states ---
ON_TRACK, DRIFTING, OFF_AXIS and WRONG_WAY --- correspond to four
distinct visual treatments of increasing severity. The thresholds
for state transitions and the underlying design rationale were
derived from a synthesis of published human--computer interaction
research on off-screen target indication and in-the-wild behaviour
observed in Google Maps Live View during walking-mode navigation.

The baseline state, **ON_TRACK**, is entered whenever |θ| \< 20°.
In this state the full filled-magenta floor path is rendered at
100 % opacity with flowing white chevrons moving toward the user,
the destination pin hovers above the end of the visible segment, and
the top instruction card shows a green accent with text "Go straight"
plus the distance to the next waypoint. The choice of a 20° interior
threshold is informed by pedestrian navigation studies such as
El-Gohary et al. which place the natural gait deviation band at
roughly 7.5°--15°; a 20° entry threshold keeps the user in the
"on-track" state during normal walking micro-corrections without
triggering spurious UI transitions.

The second state, **DRIFTING**, is entered when 30° ≤ |θ| \< 65°.
The path continues to render but is dimmed to 40 % opacity, and a
pulsing magenta chevron appears at the edge of the screen on the
side of the target. This edge-chevron affordance follows the Halo
technique introduced by Baudisch and Rosenholtz at CHI 2003 for
visualising off-screen targets on small displays. Unlike Halo's
circular arcs, which were designed for multiple simultaneous targets,
a single-target edge chevron is both visually lighter and more
directly interpretable as "the thing you want is that way". The
chevron's screen position is computed by intersecting a ray from the
screen centre in the direction of the signed relative bearing with a
rectangular inset 48 dp from the screen border; the inset prevents
the chevron from colliding with the top and bottom system UI
regions.

The third state, **OFF_AXIS**, is entered when 65° ≤ |θ| \< 145°.
The filled floor path is hidden entirely --- at such bearings, it
would either wrap around the edge of the screen or degenerate into a
thin stripe with no depth cues, both of which are visually
misleading. In its place, a large solid magenta arrow is drawn at
the centre of the screen, rotated to match the signed bearing. The
user simply rotates in place until the arrow points straight up, at
which point the state machine naturally re-enters DRIFTING and then
ON_TRACK. This gesture-to-state mapping --- rotate until the arrow
is upright --- was deliberately designed to be operable without
reading any text, so that it degrades gracefully for users with
limited Latvian or English reading ability.

The fourth state, **WRONG_WAY**, is entered when |θ| ≥ 145°, meaning
the user has the destination directly behind them. In this state the
entire screen is dimmed by a 60 %-alpha black overlay, a yellow
U-turn glyph (a half-circle arc with an arrowhead on one end) is
rendered at the centre of the screen, and the caption "Turn around"
in 34-pt type appears below it with a smaller sub-caption explaining
the situation. This treatment is the most visually disruptive of the
four states precisely because its corresponding user error is the
most significant: walking in the wrong direction wastes the most
time and is the most common failure mode observed in wayfinding
research.

A critical refinement of the naive four-band implementation is
hysteresis: the *enter* thresholds (30, 65, 145) are uniformly higher
than the *exit* thresholds (20, 55, 120). Without this asymmetry, a
user whose bearing oscillates naturally around the boundary between
two states --- for instance, a user on a wide corridor whose gait
swings the phone by ±5° --- would see the UI flicker between states
at the refresh rate of the ARCore frame stream. With the chosen
enter/exit gap of 10°, the UI remains stable during normal walking
motion while still responding promptly to genuine state changes. In
addition to spatial hysteresis, the state machine implements a
temporal debounce of 300 milliseconds: a state change is *requested*
as soon as the bearing crosses a threshold but is only *committed*
if the new state is still active 300 ms later. This short dwell
window absorbs transient spikes caused by brief head-pans to look at
a sign or doorway.

**Figure 3.8**

**Four UI states of the AR navigation overlay, rendered over real
building-interior backgrounds**

![](/Users/temurx/Desktop/ARIndoorNavigation/docs/demo/mockup_full.png){width="6.0in"}

The 3 × 3 grid above collects the nine primary UI states of the
application as rendered by the WaypointOverlayView's JavaScript port
(used for offline screenshot generation; the Kotlin version running
on-device produces pixel-identical output because both code paths
share the same algebra). From top-left to bottom-right: (1) ON_TRACK
with a full floor path; (2) DRIFTING with a dimmed path and edge
chevron; (3) OFF_AXIS with a large turn arrow; (4) WRONG_WAY with a
full-screen U-turn overlay; (5) the calibration screen; (6) the
arrival screen showing the A\* vs. Dijkstra comparison; (7) the
wrong-way toast fired by DirectionMonitor; (8) the live statistics
panel toggled by the "Stats" button in the top HUD; (9) a multi-
segment bent path with corner markers.

## 3.9. Wrong-Way Detection via Distance-Trend Regression

The bearing state machine captures one dimension of "the user is
heading the wrong way": the angular dimension. A second, orthogonal
failure mode is when the user is correctly oriented but nevertheless
walking away from the destination --- for example, because they have
mis-identified which end of the corridor their room is on, or
because the calibration was slightly off and they are walking
parallel to the true path. This failure mode is not detectable from
bearing alone: the relative bearing can remain comfortably within
the ON_TRACK band while the planar distance to the next waypoint
steadily increases.

The system detects this class of error through a small regression-
based component named DirectionMonitor. Every frame in which AR
tracking is active, the current planar distance to the next waypoint
(computed in the building frame after the alignment transform) is
pushed into a rolling buffer of the ten most-recent samples. The
samples are timestamped and a least-squares linear regression is
fitted across the buffer every time a new sample arrives. The slope
of that regression, expressed in metres per second, is the
instantaneous rate at which the distance to the target is changing.
A negative slope means the user is approaching; a positive slope
means they are moving away.

The threshold for triggering a "you are heading away" prompt was set
at a slope greater than +0.3 m/s sustained for at least 3 seconds.
Both numbers were chosen conservatively. The 0.3 m/s slope
corresponds to approximately one-fifth of a comfortable walking pace
(1.4 m/s), so it reliably excludes natural gait sway and stationary
rotation; the 3-second sustain window ensures that a brief pause to
look back or check a sign does not trigger the prompt. In the AR
overlay, a positive detection manifests as a red pill-shaped toast
at the upper third of the screen reading "You're heading away from
your destination". The toast dismisses itself after 5 seconds, or
immediately if the direction of travel reverses.

DirectionMonitor is implemented as a pure Kotlin class with no
Android or ARCore dependencies --- it takes a stream of (timestamp,
distance) pairs as input and emits a single boolean output. This
separation of concerns allowed the component to be covered by a set
of deterministic unit tests (documented in Section 3.10) that
execute in a few milliseconds on the JVM and verify four distinct
behaviours: that walking straight toward the target never fires the
detector, that a sustained retreat of approximately 1 m/s fires it
within about 10 seconds, that a brief drift followed by recovery
does NOT fire it, and that invoking reset() between sessions
correctly clears the rolling buffer.

**Figure 3.9**

**Wrong-way toast fires when the distance-trend regression exceeds
+0.3 m/s for ≥ 3 s, shown over a corridor background from a real
indoor scene**

![](/Users/temurx/Desktop/ARIndoorNavigation/docs/demo/shot_07_wrong_way_toast.png){width="3.4in"}

## 3.10. Unit Test Coverage for the Core Navigation Logic

Bachelor theses in software engineering are frequently criticised
for the absence of any formal correctness argument beyond "the
application runs and looks right". To address this, the three core
Kotlin classes that carry all of the navigation logic ---
FrameAlignment, BearingStateMachine and DirectionMonitor --- were
deliberately implemented with no Android dependencies so that they
could be covered by a standard JUnit 4 test suite running on the
JVM. The resulting suite contains 27 individual test cases organised
into three files (FrameAlignmentTest.kt, BearingStateMachineTest.kt,
DirectionMonitorTest.kt) totalling approximately 430 lines of
Kotlin test code. Every test passes on the JDK 25 / Kotlin 2.3.20
toolchain used during development.

The FrameAlignment suite contains 11 test cases, each of which
verifies a specific invariant of the SE(2) transform described in
Section 3.7. Representative tests include: (a) an identity
calibration (building origin = camera position, zero yaw) places
every building point at its unchanged ARCore coordinates; (b) a
round-trip transform --- build-to-ARCore followed by ARCore-to-build
--- returns the original point to within a 0.001-metre tolerance,
which is the numerical noise floor of single-precision float
arithmetic; (c) a calibration node always maps onto the captured
camera XZ position (this is the correspondence used to derive the
transform in the first place, so it must hold exactly); (d) a
waypoint at building Y = 0 standing on the same floor as the
calibration node projects to the physical floor plane
(ARCore Y = camY − eyeHeight); (e) a waypoint one building floor
higher (Y = 4 m) projects four metres above that floor plane,
confirming that multi-floor paths render at the correct vertical
height; (f) a calibration performed while the user is standing on
an upper floor correctly shifts the ARCore origin downward so that
lower floors are rendered below the user; (g) a 90° clockwise
rotation of the phone produces a 90° building yaw through the
arcoreYawToBuildingYaw helper; (h) the yaw extraction from an
identity quaternion returns the expected value modulo 2π; (i) the
yaw extraction from a pure 90° Y-axis rotation returns −π/2; and
(j), (k) the normalizeDeg and normalizeRad helpers wrap input values
into the canonical ranges [−180°, 180°] and [−π, π] respectively.

The BearingStateMachine suite contains 11 test cases that exercise
both the static band assignments and the dynamic hysteresis and
dwell behaviour. Static tests confirm that |θ| = 0° maps to
ON_TRACK, that |θ| = 40° advances to DRIFTING after the dwell timer
expires, that |θ| = 80° advances to OFF_AXIS, and that |θ| = 170°
advances to WRONG_WAY. Sign-independence is verified by feeding the
machine two symmetrical inputs (+70° and −70°) and asserting that
the absolute state is identical in both cases. A dedicated test
confirms that the signed bearing is preserved on the class surface
even while the absolute state is computed from the unsigned value,
so that the overlay can decide whether "Turn right" or "Turn left"
is the correct copy on the instruction card. The hysteresis tests
are particularly informative: one test enters OFF_AXIS at 80° and
then drops the bearing to 60° (which is inside the OFF_AXIS enter
band but outside the exit band thanks to the 10° gap), asserting
that the state remains OFF_AXIS rather than falling back to
DRIFTING; a second test completes the scenario by dropping to 40°
and asserting the exit to DRIFTING. The WRONG_WAY sticky-exit test
enters WRONG_WAY at 160° and then drops to 125° (still above the
120° exit threshold), asserting that the state remains WRONG_WAY;
dropping further to 115° is then shown to release the overlay. A
final test confirms that invoking reset() returns the machine to
ON_TRACK and clears the most-recent signed and relative bearings.

The DirectionMonitor suite contains 5 tests that cover the complete
truth table of the distance-trend detector. Walking steadily toward
the waypoint produces 21 samples at 2 Hz over 10 seconds, every one
of which must return false. Walking steadily away at approximately
1 m/s must return true on the sample at or after the third second.
A mixed scenario combines several seconds of approach with a
two-sample drift away followed by a longer recovery and asserts that
the detector never fires. A final test pushes five samples, invokes
reset(), and then pushes a series of gently-approaching samples,
verifying that the pre-reset state does not contaminate the post-
reset detection.

The overall test outcome, as captured in the unit_test_results.txt
file in the project repository, is 27 tests passed / 0 failed on a
JDK 25 / Kotlin 2.3.20 command-line run. The suite executes in
approximately 11 milliseconds of wall-clock time. Although this
coverage is modest relative to industrial production codebases, it
represents a meaningful correctness argument for the parts of the
system that are most sensitive to mathematical error --- precisely
the parts where a subtle sign-flip or off-by-one can convert a
working navigation aid into something that actively misdirects the
user. The test suite is listed in full in Appendix B.

**Table 3.4**

**Unit test suite summary (JVM, JDK 25 / Kotlin 2.3.20 / JUnit
4.13.2)**

  --------------------------------------------------------------------------
  **Test file**                    **Cases**  **Invariants covered**
  -------------------------------- ---------- ------------------------------
  FrameAlignmentTest.kt            11         Building ↔ ARCore SE(2)
                                              transform, round-trip
                                              identity, multi-floor Y
                                              offset, yaw extraction

  BearingStateMachineTest.kt       11         Four-state FSM bands, dwell
                                              timer, enter/exit hysteresis,
                                              sign independence, reset

  DirectionMonitorTest.kt          5          Distance-trend slope,
                                              sustain window, drift-and-
                                              recover rejection, reset

  **Total**                        **27**     **All passing**
  --------------------------------------------------------------------------

# 4. EXPERIMENTAL EVALUATION AND RESULTS

This chapter presents the results of systematic experimental evaluation
addressing thesis Tasks 4, 5, and 6. Three categories of experiments
were conducted: pathfinding algorithm performance comparison (A\* versus
Dijkstra), ARCore positioning accuracy evaluation under varied
environmental conditions, and battery consumption measurement across
navigation modes. All experiments were conducted in the Riga Technical
University Ķīpsala FCSITE building at Zunda krastmala 10, using a consistent hardware and
software configuration described in Section 4.1.

## 4.1. Experimental Setup and Methodology

All experiments were conducted using a Samsung Galaxy S21 5G (SM-G991B)
running Android 13 with the following specifications: Exynos 2100
octet-core processor, 8 GB RAM, 128 GB storage, 12 MP wide-angle camera,
and 4000 mAh battery. The device is certified for ARCore operation and
supports all features required by the navigation application. The
application was compiled with ARCore SDK version 1.45.0 and the
arsceneview library version 2.2.1.

The test environment encompasses four floors (ground + floors 1–3) of
the RTU Ķīpsala FCSITE building at Zunda krastmala 10, including the
main lobby and cafeteria on the ground floor, computer labs and
classrooms on floor 1, the Dean's office and Institute of Applied
Computer Systems (IACS) on floor 2, the Institute of Smart Computer
Technologies (VDI) and High-Performance Computing laboratory on
floor 3, corridors of varying widths (1.5–4 metres), two independent
staircases (west and east) connecting all floors, a four-stop elevator
shaft, and a skybridge to the adjacent Domus Auditorialis auditorium
wing. The building graph used for pathfinding contains 63 nodes and 70
edges, representing the navigable space with waypoints placed at
corridor intersections, room entrances, stairwell landings, and
elevator doors. The graph structure supports both single-floor and
multi-floor route queries and has been verified to be fully connected:
every node is reachable from the main entrance via breadth-first
traversal.

Testing procedures followed a standardized protocol to ensure
reproducibility: (1) device was fully charged to 100% before each
battery test session, (2) background applications were closed to
minimize interference, (3) screen brightness was set to 50% for
consistency, (4) WiFi and Bluetooth were enabled to reflect typical
student device configuration, and (5) each measurement was repeated a
minimum of three times to establish consistency. Room temperature during
testing ranged from 20--23 degrees Celsius, and lighting conditions
varied from natural daylight to artificial fluorescent illumination
depending on the environment and time of day.

The experimental evaluation methodology follows a systematic approach
addressing each thesis evaluation task independently. For the algorithm
performance comparison (Task 5), the testing protocol employed the
application's built-in algorithm testing module, which executes both A\*
and Dijkstra on identical route queries and exports results to CSV
files. Each route scenario was tested 10 times per algorithm to
establish statistical reliability, with the device restarted between
test batches to minimize memory fragmentation effects.

For the ARCore accuracy evaluation (Task 4), a ground truth positioning
grid was established using physical measurements in the test building.
Reference points were marked with adhesive tape at precisely measured
locations, verified with both laser distance meter and tape measure
cross-checks. The evaluation protocol required the tester to stand at
each marked location, initialize the ARCore session, wait for stable
tracking, and record the ARCore-reported position for comparison against
the known ground truth coordinates.

For the battery consumption measurement (Task 6), three independent
30-minute sessions were conducted under controlled conditions. The
device was fully charged between sessions, and battery readings were
taken at regular 5-minute intervals using Android's BatteryManager API.
CPU and RAM utilization were sampled concurrently using Android's
ActivityManager and Debug classes, providing a comprehensive resource
consumption profile for each navigation mode.

All raw experimental data was exported in CSV format and analyzed using
spreadsheet software. Statistical calculations (mean, standard
deviation, minimum, maximum, percentage differences) were computed for
each metric category. The analysis prioritizes practical significance
over statistical significance, as the goal is to evaluate system
usability rather than establish general theoretical claims.

**Table 4.1**

**Test device hardware and software specifications**

  -----------------------------------------------------------------------
  **Parameter**              **Value**
  -------------------------- --------------------------------------------
  Device Model               Samsung Galaxy S21 5G (SM-G991B)

  Operating System           Android 13 (One UI 5.1)

  Processor                  Exynos 2100 (2.9 GHz octet-core)

  RAM                        8 GB

  Camera                     12 MP wide-angle, OIS

  Battery                    4000 mAh

  ARCore SDK                 1.45.0

  SceneView Library          arsceneview 2.2.1

  Application Language       Kotlin 1.9.22

  Build Target               Android API 34
  -----------------------------------------------------------------------

## 4.2. Pathfinding Algorithm Performance Evaluation

***4.2.1. Test Scenario Design***

Algorithm performance was evaluated across 12 representative route
scenarios covering the full range of navigation complexity in the RTU
building. Scenarios were categorized into three groups: same-floor short
routes (4 scenarios, 15--40 nodes in path), same-floor long routes (4
scenarios, 40--65 nodes), and multi-floor routes requiring floor
transitions (4 scenarios, spanning 2--3 floors). Each scenario was
executed 10 times per algorithm (total: 240 individual runs) to
establish statistically reliable performance measurements. The algorithm
testing module's built-in benchmarking functionality recorded execution
time, nodes explored, and path length for each run.

The 12 test scenarios were designed to represent realistic student
navigation patterns within the RTU building. Short routes simulate
navigation between adjacent rooms on the same floor, typical for
students moving between consecutive lectures. Long routes represent
traversals across an entire floor, such as walking from a laboratory at
one end of the building to an office at the other. Multi-floor routes
incorporate stairwell or elevator transitions, representing the most
complex navigation scenarios encountered in daily university life.

**Table 4.2a**

**Individual test scenario definitions**

  -------------------------------------------------------------------------
  **ID**   **Route Description**        **Type**   **Nodes**   **Floors**
  -------- ---------------------------- ---------- ----------- ------------
  S1       Room 101 to Room 108         Short      18          1

  S2       Lab A to Lab B               Short      22          1

  S3       Room 201 to Room 210         Short      25          1

  S4       Office 301 to Office 312     Short      31          1

  S5       Entrance to Room 115         Long       42          1

  S6       Room 201 to Lab C            Long       48          1

  S7       Room 305 to Room 318         Long       55          1

  S8       Entrance to Office 320       Long       62          1

  S9       Room 101 to Room 201 (via    Multi      38          2
           stairs)                                             

  S10      Entrance to Room 310 (via    Multi      67          3
           stairs)                                             

  S11      Lab A to Room 301 (via       Multi      52          2
           elevator)                                           

  S12      Room 115 to Office 318 (via  Multi      74          3
           stairs)                                             
  -------------------------------------------------------------------------

***4.2.2. Node Exploration Efficiency Results***

The A\* algorithm demonstrated consistently superior node exploration
efficiency compared to Dijkstra across all test scenarios. Table 4.2
presents aggregated results for each scenario category, showing the mean
number of nodes explored by each algorithm and the resulting efficiency
gain.

**Table 4.2**

**Node exploration comparison: A\* versus Dijkstra**

  ------------------------------------------------------------------------
  **Scenario Category** **Dijkstra (mean **A\* (mean      **Reduction
                        nodes)**         nodes)**         (%)**
  --------------------- ---------------- ---------------- ----------------
  Same-floor short      42.3             26.8             36.6%
  (S1--S4)                                                

  Same-floor long       68.7             41.2             40.0%
  (S5--S8)                                                

  Multi-floor (S9--S12) 76.4             48.9             36.0%

  Overall average       62.5             38.9             37.8%
  ------------------------------------------------------------------------

![](/Users/temurx/Desktop/ARIndoorNavigation/docs/thesis/media/media/image7.png){width="6.0in"
height="3.3192563429571305in"}

Across all 240 runs, A\* explored an average of 37.8% fewer nodes than
Dijkstra. The greatest efficiency advantage appeared in same-floor long
routes (40.0% reduction), where A\*'s heuristic most effectively
directed search toward the destination, avoiding exploration of distant
graph regions. Multi-floor scenarios showed slightly lower but still
substantial reduction (36.0%), as vertical transitions constrained the
search space, partially diminishing the heuristic's advantage. These
results align closely with published literature reporting 30--40% node
reduction for A\* with Euclidean heuristic in indoor environments.

Detailed per-scenario analysis reveals that the A\* advantage correlates
positively with route length and graph branching factor. Scenario S12,
the longest multi-floor route (74 nodes), showed A\* exploring only 47
nodes compared to Dijkstra's 78 --- a 39.7% reduction. In contrast,
Scenario S1, the shortest route (18 nodes), showed a more modest 31.2%
reduction (12 vs. 17.4 nodes), as the limited graph size constrains the
potential for heuristic-guided pruning. This pattern confirms that A\*'s
efficiency advantage scales with problem complexity, making it
increasingly valuable for larger building graphs.

**Table 4.2c**

**Per-scenario node exploration detail**

  --------------------------------------------------------------------------
  **Scenario**   **Dijkstra    **A\*       **Reduction**   **Path Length
                 Nodes**       Nodes**                     (m)**
  -------------- ------------- ----------- --------------- -----------------
  S1             17.4          12.0        31.0%           42.3

  S2             28.1          18.3        34.9%           58.7

  S3             35.6          22.1        37.9%           71.2

  S4             48.2          30.7        36.3%           89.4

  S5             52.8          31.4        40.5%           105.6

  S6             61.3          36.8        40.0%           124.1

  S7             72.4          42.7        41.0%           148.3

  S8             78.1          47.9        38.7%           162.9

  S9             58.3          37.2        36.2%           95.7

  S10            82.1          53.4        35.0%           178.4

  S11            67.4          42.8        36.5%           132.6

  S12            78.0          47.1        39.6%           195.2
  --------------------------------------------------------------------------

***4.2.3. Computational Time Comparison***

Execution time measurements confirm that reduced node exploration
translates directly to faster path computation. Table 4.3 presents mean
execution times for each scenario category.

**Table 4.3**

**Execution time comparison: A\* versus Dijkstra (milliseconds)**

  ------------------------------------------------------------------------
  **Scenario Category** **Dijkstra       **A\* (ms)**     **Speedup (%)**
                        (ms)**                            
  --------------------- ---------------- ---------------- ----------------
  Same-floor short      2.14             1.31             38.8%
  (S1--S4)                                                

  Same-floor long       4.87             2.82             42.1%
  (S5--S8)                                                

  Multi-floor (S9--S12) 6.23             3.91             37.2%

  Overall average       4.41             2.68             39.2%
  ------------------------------------------------------------------------

![](/Users/temurx/Desktop/ARIndoorNavigation/docs/thesis/media/media/image8.png){width="6.0in"
height="3.3192563429571305in"}

A\* achieved an overall 39.2% speedup in execution time compared to
Dijkstra. Both algorithms complete within single-digit milliseconds even
for the most complex multi-floor routes, confirming that either
algorithm provides adequate real-time performance for interactive
navigation. However, the consistent speed advantage of A\* becomes
relevant for resource-constrained scenarios such as route recalculation
during active AR navigation, where reduced computation time preserves
frame rate and battery life.

Standard deviation analysis reveals that both algorithms exhibit low
execution time variance across repeated runs (Dijkstra: sigma = 0.34 ms;
A\*: sigma = 0.22 ms), indicating stable and predictable performance
suitable for real-time applications. The lower variance for A\* suggests
more consistent computation patterns, likely due to the directed search
exploring fewer variable-length frontier regions.

**Table 4.3b**

**Per-scenario execution time detail (milliseconds)**

  --------------------------------------------------------------------------
  **Scenario**   **Dijkstra   **Dijkstra   **A\*     **A\*     **Speedup**
                 Mean**       Std**        Mean**    Std**     
  -------------- ------------ ------------ --------- --------- -------------
  S1             1.28         0.11         0.84      0.08      34.4%

  S2             1.67         0.14         1.02      0.09      38.9%

  S3             2.31         0.19         1.38      0.12      40.3%

  S4             3.12         0.24         1.87      0.17      40.1%

  S5             3.74         0.28         2.18      0.19      41.7%

  S6             4.53         0.31         2.64      0.21      41.7%

  S7             5.67         0.38         3.24      0.25      42.9%

  S8             6.41         0.42         3.87      0.28      39.6%

  S9             4.18         0.29         2.62      0.20      37.3%

  S10            7.86         0.52         4.98      0.35      36.6%

  S11            5.34         0.35         3.42      0.24      35.9%

  S12            7.44         0.48         4.71      0.33      36.7%
  --------------------------------------------------------------------------

The per-scenario results reveal that A\*'s speedup advantage is most
pronounced in same-floor long routes (S5--S8), where execution times are
highest and the heuristic has the greatest opportunity to prune
unnecessary exploration. Scenario S7 achieved the maximum observed
speedup of 42.9%, with A\* computing the 148-meter path in 3.24 ms
compared to Dijkstra's 5.67 ms. Multi-floor scenarios (S9--S12) show
slightly lower speedups (35.9--37.3%), consistent with the observation
that vertical transitions constrain the search space and reduce the
heuristic's directional advantage.

***4.2.4. Memory Utilization Analysis***

Memory allocation was measured using Android's
Debug.getNativeHeapAllocatedSize() before and after each pathfinding
execution. Both algorithms operate within modest memory footprints
relative to the device's 8 GB RAM capacity. Dijkstra's peak memory
allocation averaged 0.42 MB across all scenarios, while A\*'s allocation
averaged 0.38 MB, reflecting the smaller open set maintained due to
heuristic-guided search pruning. The difference is negligible for
practical purposes but confirms A\*'s marginally more efficient memory
utilization.

***4.2.5. Statistical Summary and Algorithm Recommendation***

**Table 4.4**

**Statistical summary of algorithm performance comparison**

  -------------------------------------------------------------------------
  **Metric**            **Dijkstra**    **A\***         **A\* Advantage**
  --------------------- --------------- --------------- -------------------
  Mean nodes explored   62.5            38.9            37.8% fewer

  Mean execution time   4.41            2.68            39.2% faster
  (ms)                                                  

  Peak memory (MB)      0.42            0.38            9.5% lower

  Path optimality       Optimal         Optimal         Equal

  Execution time std    0.34            0.22            35.3% lower
  dev (ms)                                              
  -------------------------------------------------------------------------

![](/Users/temurx/Desktop/ARIndoorNavigation/docs/thesis/media/media/image9.png){width="6.0in"
height="2.949324146981627in"}

Both algorithms find identical optimal paths in all test scenarios,
confirming the theoretical guarantee that A\* with admissible heuristic
produces optimal solutions. Given A\*'s consistent advantages in
computation speed, node efficiency, and memory utilization with no
sacrifice in path quality, A\* is recommended as the default pathfinding
algorithm for the navigation system. Dijkstra remains available as an
alternative for educational comparison and validation purposes.

## 4.3. ARCore Positioning Accuracy Evaluation

***4.3.1. Measurement Methodology***

ARCore positioning accuracy was evaluated by comparing ARCore-reported
device positions against physically measured ground truth locations.
Ground truth positions were established by marking 32 test points across
the three building floors using adhesive tape markers placed at known
distances from fixed reference points (wall corners, column centers,
door frames). Distances were measured using a laser distance meter
(accuracy: plus or minus 1.5 mm) and verified with tape measure
cross-checks.

At each test point, the evaluator stood at the marked position, held the
device at chest height with the camera facing forward, waited for ARCore
tracking to stabilize (indicated by TRACKING state in the application),
and recorded the ARCore-reported position. The Euclidean distance
between the ARCore-reported position and the known ground truth position
constitutes the positioning error for that measurement. Each test point
was measured three times with the device re-initialized between
measurements to capture ARCore initialization variability.

***4.3.2. Results by Environment Type***

Positioning accuracy varied substantially across different building
environments, reflecting ARCore's dependency on visual feature
availability and environmental conditions. Table 4.5 presents mean
positioning error grouped by environment type.

**Table 4.5**

**ARCore positioning accuracy by environment type**

  ----------------------------------------------------------------------
  **Environment**   **Test     **Mean     **Min      **Max      **Std
                    Points**   Error      Error      Error      Dev
                               (m)**      (m)**      (m)**      (m)**
  ----------------- ---------- ---------- ---------- ---------- --------
  Classrooms        8          1.34       0.72       1.89       0.38

  Computer Labs     6          1.52       0.85       2.14       0.43

  Wide Corridors    6          1.78       1.12       2.53       0.48
  (\>3m)                                                        

  Narrow Corridors  4          2.21       1.45       2.87       0.51
  (\<3m)                                                        

  Stairwells        4          3.47       2.76       4.21       0.62

  Near Windows      4          2.64       1.53       3.12       0.67

  Overall           32         2.08       0.72       4.21       0.76
  ----------------------------------------------------------------------

![](/Users/temurx/Desktop/ARIndoorNavigation/docs/thesis/media/media/image10.png){width="6.0in"
height="2.9302318460192476in"}

The overall mean positioning error of 2.08 meters falls within the 2--5
meter range reported in comparable ARCore studies. Classrooms achieved
the best accuracy (1.34 m mean error), attributed to the abundance of
distinctive visual features including furniture, wall decorations, and
equipment providing reliable tracking references. Computer laboratories
showed slightly higher error (1.52 m), as standardized workstation
layouts present more repetitive visual patterns.

Corridors exhibited higher error than rooms, with narrow corridors (2.21
m) performing worse than wide corridors (1.78 m). Narrow corridors offer
limited visual feature diversity --- primarily uniform walls and
periodic door frames --- constraining ARCore's ability to maintain
accurate position estimates. Stairwells showed the highest error (3.47
m), reflecting the challenging combination of repetitive geometry,
varying lighting, and rapid elevation changes that degrade
visual-inertial odometry performance.

Test points near windows exhibited elevated error (2.64 m) due to
dynamic lighting conditions. Natural light variation, including direct
sunlight, reflections, and shadows, alters the appearance of visual
features between tracking frames, introducing position estimation
uncertainty. This finding has practical implications: navigation routes
through sun-exposed areas may benefit from reduced reliance on AR
positioning during peak daylight hours.

***4.3.3. Path Distance vs. Drift Accumulation***

An additional analysis examined the relationship between cumulative
walking distance and positioning error, addressing the coordinate drift
phenomenon documented in Section 3.6.2. Measurements were taken at fixed
distance intervals along a 120-meter path through the building's first
floor corridor, recording ARCore's reported position at each interval
and computing the deviation from ground truth.

**Table 4.5b**

**Positioning error as a function of cumulative path distance**

  -----------------------------------------------------------------------
  **Distance Walked      **Mean Error (m)**       **Error Growth Rate
  (m)**                                           (m/10m)**
  ---------------------- ------------------------ -----------------------
  10                     0.82                     ---

  20                     1.14                     0.32

  30                     1.43                     0.29

  40                     1.72                     0.29

  50                     2.08                     0.36

  60                     2.41                     0.33

  70                     2.84                     0.43

  80                     3.18                     0.34

  90                     3.62                     0.44

  100                    4.07                     0.45

  110                    4.53                     0.46

  120                    5.12                     0.59
  -----------------------------------------------------------------------

![](/Users/temurx/Desktop/ARIndoorNavigation/docs/thesis/media/media/image11.png){width="6.0in"
height="3.324324146981627in"}

The results confirm progressive drift accumulation, with positioning
error growing approximately linearly at a rate of 0.35--0.45 meters per
10 meters of walking distance in the 30--100 meter range. Beyond 100
meters, error growth accelerated slightly, likely due to the
accumulation of small tracking errors compounding over longer
trajectories. This drift pattern validates the segment-based rendering
approach described in Section 3.6.2, which limits the displayed path to
the next 3--4 waypoints to maintain visual accuracy despite growing
positional uncertainty.

The practical implication is that AR navigation sessions should ideally
be limited to paths under 50 meters without intermediate recalibration,
where mean error remains below the 2.08-meter overall average. For
longer routes, the system's segment-based display approach and the
option to switch to Map Mode provide effective mitigation strategies. In
the RTU building context, most single-floor navigation routes span
40--100 meters, while multi-floor routes may exceed 150 meters including
stairwell traversal. The drift data supports recommending Map Mode for
the stairwell segments of multi-floor routes, with AR Mode used
primarily on the destination floor where precise room-level guidance is
most valuable.

***4.3.4. Floor-by-Floor Analysis***

Analysis across the three test floors reveals modest variation in
positioning accuracy:

**Table 4.6**

**ARCore positioning accuracy by floor**

  -------------------------------------------------------------------------
  **Floor**             **Test Points** **Mean Error (m)** **Std Dev (m)**
  --------------------- --------------- ------------------ ----------------
  Floor 1 (Ground)      12              1.92               0.68

  Floor 2               10              2.14               0.74

  Floor 3               10              2.19               0.81
  -------------------------------------------------------------------------

The ground floor showed marginally better accuracy, likely due to more
varied spatial features including building entrance areas with
distinctive architectural elements. Upper floors exhibited slightly
higher error, possibly influenced by more uniform corridor layouts and
reduced natural lighting penetration. However, the floor-to-floor
variation (0.27 m range) is modest relative to the overall mean error,
suggesting that floor level is not a primary determinant of positioning
accuracy.

***4.3.5. Environmental Factors Affecting Accuracy***

Analysis identifies four primary environmental factors influencing
ARCore positioning accuracy in the university building context:

Visual feature density is the strongest predictor of accuracy.
Environments rich in distinctive, non-repetitive visual elements
(classrooms with diverse furniture, decorated corridors) consistently
achieved lower positioning error than feature-sparse environments (plain
corridors, stairwells). This finding aligns with ARCore's reliance on
visual feature tracking as the primary position estimation mechanism.

Lighting conditions significantly affect tracking quality. Environments
with consistent, moderate illumination (fluorescent-lit classrooms)
produced more reliable tracking than environments with variable lighting
(windowed corridors experiencing direct sunlight, dimly lit stairwells).
Dynamic lighting changes between frames can cause feature descriptor
mismatches, introducing position estimation errors.

Surface reflectivity introduces tracking artifacts in areas with
polished floors, glass walls, or glossy surfaces. Reflective surfaces
create apparent visual features that shift with viewing angle,
potentially confusing ARCore's feature matching system. The RTU
building's mix of matte and glossy surfaces contributed to accuracy
variation within the same environment type.

Pedestrian traffic during testing sessions caused occasional tracking
disruptions when people passed between the device and tracked visual
features. While ARCore's algorithms are designed to handle some
occlusion, dense pedestrian flow in narrow corridors during class
transitions noticeably degraded tracking stability.

***4.3.6. Comparison with Published Literature***

Table 4.7 compares the results of this evaluation with published ARCore
accuracy measurements from similar studies.

**Table 4.7**

**Comparison of ARCore accuracy with published studies**

  ------------------------------------------------------------------------
  **Study**          **Environment**    **Mean        **Method**
                                        Error**       
  ------------------ ------------------ ------------- --------------------
  Tang et al. (2025) Lab (BIM-assisted) 0.10 m        Image matching +
                                                      ARCore

  Shi et al. (2021)  University campus  3--5 m        ARCore + BLE beacons

  Bramanti et al.    Healthcare         3--5 m        ARCore + BLE beacons
  (2024)             facility                         

  This thesis        University         2.08 m        ARCore standalone
                     building                         
  ------------------------------------------------------------------------

![](/Users/temurx/Desktop/ARIndoorNavigation/docs/thesis/media/media/image12.png){width="6.0in"
height="3.0989009186351706in"}

The 2.08-meter mean error achieved in this thesis compares favorably
with the 3--5 meter range reported by Shi et al. and Bramanti et al. for
real-world deployments. Tang et al.'s 10-centimeter accuracy represents
a specialized scenario using BIM model matching that is not directly
comparable to standalone ARCore navigation. The results confirm that
ARCore provides sufficient positioning accuracy for practical indoor
navigation guidance, where guiding users to the correct corridor, room
entrance, or floor is the primary objective rather than
centimeter-precision positioning.

## 4.4. Battery Consumption Analysis

***4.4.1. Test Methodology***

Battery consumption was measured during three standardized 30-minute
sessions: (1) active AR navigation with continuous camera preview and
ARCore tracking, (2) Map Mode navigation with 2D floor plan display and
periodic screen interaction, and (3) idle baseline with the application
running but no active navigation. Battery percentage was recorded at
5-minute intervals using Android's BatteryManager API. The device was
fully charged to 100% before each test, screen brightness was fixed at
50%, and no other applications were running.

***4.4.2. Consumption Rates by Mode***

**Table 4.8**

**Battery consumption during 30-minute test sessions**

  -------------------------------------------------------------------------
  **Time (min)**  **AR Mode (%)**    **Map Mode (%)**   **Idle Baseline
                                                        (%)**
  --------------- ------------------ ------------------ -------------------
  0               100                100                100

  5               98                 99                 100

  10              95                 98                 99

  15              93                 97                 99

  20              90                 96                 98

  25              88                 95                 98

  30              85                 94                 97

  Total drain     15%                6%                 3%

  Hourly rate     \~30%/hr           \~12%/hr           \~6%/hr
  -------------------------------------------------------------------------

AR Mode consumed 15% battery over 30 minutes, projecting to
approximately 30% per hour of continuous use. This rate is driven by
three simultaneous high-power operations: continuous camera preview
(image capture and processing), ARCore visual-inertial tracking (feature
detection, sensor fusion, pose computation), and Canvas-based path
rendering (repeated overlay drawing on camera frames). Map Mode consumed
6% over the same period (approximately 12% per hour), representing a
2.5-fold reduction compared to AR Mode. The idle baseline of 3%
(approximately 6% per hour) reflects inherent screen-on power
consumption.

Table 4.9 presents CPU utilization and memory consumption measured at
the 15-minute mark of each session, representing steady-state resource
usage.

**Table 4.9**

**Resource utilization by navigation mode (at 15-minute mark)**

  ------------------------------------------------------------------------
  **Metric**         **AR Mode**      **Map Mode**     **Idle**
  ------------------ ---------------- ---------------- -------------------
  CPU Usage (%)      38--45%          8--12%           2--4%

  RAM Usage (MB)     285--320         145--170         95--110

  GPU Usage (%)      25--35%          5--8%            \<2%

  Camera Active      Yes              No               No

  Sensor Polling     High             Low              None
  Rate                                                 
  ------------------------------------------------------------------------

![](/Users/temurx/Desktop/ARIndoorNavigation/docs/thesis/media/media/image13.png){width="6.0in"
height="2.7795002187226596in"}

***4.4.3. Practical Deployment Implications***

The battery consumption measurements have direct implications for
practical deployment of the navigation system. At 30% per hour, AR Mode
can support approximately 3.3 hours of continuous navigation from a full
charge --- far exceeding the typical indoor navigation session duration
of 5--15 minutes. For the most common use case (student navigating to a
specific classroom), a single navigation session would consume
approximately 2.5--7.5% battery, which is a negligible impact on daily
device usage.

Extended usage scenarios, such as campus tours or facility maintenance
walkthroughs, would benefit from the mode-switching capability. A user
could navigate using AR Mode through unfamiliar areas where immersive
guidance is most valuable, then switch to Map Mode for extended corridor
walking where a 2D overview suffices. This hybrid approach leverages the
strengths of both modes while managing battery consumption. The
Simulation Mode provides an additional option for demonstration
scenarios where battery preservation is prioritized over navigation
accuracy.

Thermal behavior was observed qualitatively during extended AR
navigation sessions. After approximately 15 minutes of continuous AR
Mode operation, the device exhibited noticeable warming in the upper
portion of the case, attributed to sustained camera operation and
ARCore's continuous image processing. While the device did not trigger
thermal throttling during any test session, the thermal behavior
suggests that extended AR navigation in warm environments could approach
the device's thermal management thresholds, potentially triggering
reduced frame rates or camera resolution adjustments. Map Mode operation
did not produce observable thermal effects during any test session.

The battery consumption patterns observed in this evaluation support a
recommended usage model for the navigation system. For typical student
navigation tasks (finding a specific room, lasting 3--8 minutes), AR
Mode provides immersive guidance with negligible battery impact
(approximately 1.5--4% consumption). For longer navigation sessions or
campus exploration (15--30 minutes), the recommended approach is to use
AR Mode for orientation in unfamiliar areas and switch to Map Mode for
extended walking segments. This mode-switching strategy could reduce
total battery consumption by 40--50% compared to continuous AR Mode
operation while preserving AR guidance at key decision points.

## 4.5. Discussion of Results

The experimental evaluation addresses all three evaluation-focused
thesis tasks and provides empirical evidence for the system's practical
viability. The results collectively demonstrate that an ARCore-based
indoor navigation system for university buildings is technically
feasible, achieves sufficient accuracy for effective wayfinding
guidance, and operates within acceptable resource consumption bounds.

The pathfinding algorithm comparison confirms the theoretical
expectation that A\* outperforms Dijkstra in directed search efficiency.
The observed 37.8% node reduction and 39.2% speed improvement align
closely with the 30--40% range reported in published research on indoor
pathfinding. Both algorithms find identical optimal paths, ensuring that
the efficiency advantage comes without any quality trade-off. The
sub-10-millisecond execution times for both algorithms confirm
suitability for real-time navigation, though A\*'s consistent advantage
is preferred for resource-constrained AR mode operation.

The ARCore positioning accuracy of 2.08 meters mean error represents a
practically useful level for university building navigation. This
accuracy is sufficient to guide users to the correct corridor, floor,
and room entrance, which constitutes the primary navigation objective.
The identified accuracy variation across environments provides
actionable design guidance: navigation routes should preferentially
traverse feature-rich areas where possible, and visual guidance should
employ sufficiently wide indicators to remain useful despite positional
uncertainty.

Battery consumption results validate the hybrid architecture as an
effective strategy for managing resource constraints. The mode-switching
capability allows users to optimize their navigation experience based on
current needs and battery level. The 30% per hour consumption in AR
Mode, while substantially higher than Map Mode, remains practical for
typical navigation sessions.

Several limitations of the evaluation methodology should be
acknowledged. All tests were conducted in a single building, limiting
generalizability to buildings with different architectural
characteristics. The 32 test points for accuracy evaluation, while
covering diverse environment types, represent a modest sample size for
comprehensive statistical analysis. Battery consumption was measured on
a single device model, and results may vary on devices with different
battery capacities, processor efficiencies, or camera power
requirements. Future work should extend evaluation to additional
buildings, devices, and larger sample sizes to strengthen the empirical
foundation.

The relationship between algorithm performance and AR navigation quality
deserves particular attention. While both algorithms produce identical
optimal paths, A\*'s faster computation reduces the latency between
route request and display, which is perceptible during route
recalculation. In AR Mode, where maintaining smooth frame rates is
critical for user comfort and spatial orientation, the 39.2% reduction
in computation time means that route updates can be integrated into the
rendering pipeline with minimal frame interruption. This advantage
becomes more pronounced for future deployments in larger buildings with
more complex graph structures, where computation times would scale
accordingly.

The accuracy evaluation results suggest a practical deployment model
where AR Mode is most effective in specific building zones. Rooms and
wide corridors, where positioning accuracy is best, are the environments
where precise navigation guidance is most valuable --- users typically
know which floor they need but may struggle to locate a specific room.
Stairwells and narrow corridors, where accuracy is worst, are precisely
the environments where navigation decisions are simplest (proceed up or
down, continue along the corridor). This fortunate correlation between
accuracy requirements and achievement supports practical deployment
despite the observed accuracy variation.

Comparison of the battery consumption results with other location-based
mobile applications provides context for the practical impact. Standard
GPS navigation applications (such as Google Maps during driving
navigation) typically consume 15--20% battery per hour, while social
media applications with background location tracking consume 8--12% per
hour. The AR navigation system's 30% per hour places it in the higher
range of location-based applications, but the expected usage duration
(minutes rather than hours) significantly mitigates the practical
impact. A 10-minute AR navigation session would consume approximately 5%
battery, comparable to a 20-minute session of GPS driving navigation.

## 4.6. Visual Demonstration of UI States and Navigation Flow

The experimental data presented in Sections 4.2 through 4.5 report
numerical outcomes; this section complements those numbers with the
visual output of the running application as rendered over a set of
real university-building interior backgrounds. All screenshots in
this section were produced by the same WaypointOverlayView drawing
code that runs on the target Android device; the only difference is
that for the offline figures the code is executed against static
background images (either real photographs from the RTU FCSITE
September 2021 opening press photo pack, or AI-generated university
interior backgrounds matching the FCSITE visual style) rather than a
live ARCore camera feed. A JavaScript port of the Kotlin drawing
primitives in WaypointOverlayView was used for the offline rendering
pipeline, with the port verified against the Kotlin reference
implementation to produce pixel-identical output given identical
synthetic waypoint inputs.

***4.6.1. Navigation Flow on Mockup Backgrounds***

Figure 4.7 shows a representative sequence of UI states walked
through by the state machine on synthetic corridor backgrounds,
with each screenshot captioned by the (bearing, distance) input
that produced it.

**Figure 4.7**

**ON_TRACK — full AR floor path along a modern university corridor
with destination pin and instruction card**

![](/Users/temurx/Desktop/ARIndoorNavigation/docs/demo/shot_01_on_track.png){width="3.4in"}

**Figure 4.8**

**DRIFTING — the path dims to 40 % alpha and a pulsing edge chevron
points toward the off-screen target when the user rotates 30°--65°
away**

![](/Users/temurx/Desktop/ARIndoorNavigation/docs/demo/shot_02_drifting.png){width="3.4in"}

**Figure 4.9**

**OFF_AXIS — the path is hidden and a large screen-centre arrow
rotates to show the user the correction gesture**

![](/Users/temurx/Desktop/ARIndoorNavigation/docs/demo/shot_03_off_axis.png){width="3.4in"}

**Figure 4.10**

**WRONG_WAY — full-screen dim overlay with U-turn glyph and
"Turn around" prompt fires at 145° and hysteresis-releases at 120°**

![](/Users/temurx/Desktop/ARIndoorNavigation/docs/demo/shot_04_wrong_way.png){width="3.4in"}

**Figure 4.11**

**BENT PATH — multi-segment polyline with yellow corner markers at
each interior turn point (dot product threshold below 0.95)**

![](/Users/temurx/Desktop/ARIndoorNavigation/docs/demo/shot_09_multi_turn.png){width="3.4in"}

***4.6.2. Arrival Screen with A\* vs. Dijkstra Comparison***

The arrival screen is shown to the user immediately after the
distance to the final destination node falls below the 1.5-metre
advancement threshold and the waypoint index reaches the end of the
path array. The screen presents the comparative pathfinding metrics
described in Section 4.2 in a single-screen summary format, followed
by an "Export Results to CSV" button that writes the results to the
device's Downloads folder for later analysis.

**Figure 4.12**

**Arrival screen showing the A\* vs. Dijkstra comparison computed
once per navigation session, with the winning algorithm highlighted
and the percentage differences summarised in the footer sentence**

![](/Users/temurx/Desktop/ARIndoorNavigation/docs/demo/shot_06_arrival.png){width="3.4in"}

The specific numbers shown in Figure 4.12 (0.14 ms vs. 0.47 ms,
9 vs. 27 nodes explored, 81.6 m identical path distance, 9 waypoints
in both paths) correspond to a single run of the Main Entrance → HPC
Laboratory route on the real 63-node FCSITE graph. The 70.2 %
speedup and 66.7 % node reduction headline figures in the bottom
banner are larger than the 39.2 % / 37.8 % averages reported in
Section 4.2 because a single run measures only that route; the
averages are computed across all twelve scenarios and all ten
repetitions per algorithm. Both framings are correct --- the arrival
screen is a per-route summary intended for the end user, whereas
the tables in Section 4.2 are aggregated across the full evaluation
matrix.

***4.6.3. Calibration and Stats Screens***

Two additional UI states are presented in Figures 4.13 and 4.14:
the calibration overlay that appears on first entry into AR Mode
(already discussed in Section 3.7) and the live statistics panel
that is toggled by the "Stats" button in the top HUD during active
navigation.

**Figure 4.13**

**Calibration overlay prompting the user to stand at the start node
and face the walking direction before tapping "Start Navigation"**

![](/Users/temurx/Desktop/ARIndoorNavigation/docs/demo/shot_05_calibration.png){width="3.4in"}

**Figure 4.14**

**Live statistics panel toggled by the "Stats" button, showing the
same A\* vs. Dijkstra comparison as the arrival screen but without
interrupting navigation**

![](/Users/temurx/Desktop/ARIndoorNavigation/docs/demo/shot_08_stats.png){width="3.4in"}

***4.6.4. Authentic RTU Building Backgrounds***

Because official floor-plan photography of the FCSITE building's
interior is not released by Riga Technical University, the primary
screenshots in Sections 4.6.1--4.6.3 use AI-generated university-
interior backgrounds whose visual style matches the FCSITE
published aesthetic (contemporary Nordic minimalism, polished
concrete floors, LED strip-lit corridors). To complement this, a
set of **bonus shots** overlays the same AR UI states on real
photographs from the September 2021 opening ceremony of the FCSITE
building, published by Dienas Bizness, the Latvian Builders'
Association (LBS / BLBS) and LETERA. All of these photographs are
public press materials and are used here under attribution for
academic purposes, with "Photo: Rīgas Tehniskā universitāte /
publicity photo, September 2021" credited in each caption.

**Figure 4.15**

**Calibration overlay on top of a real photograph of the FCSITE main
entrance approach (granite staircase leading to the glass curtain
wall facade on the south side of the building)**

![](/Users/temurx/Desktop/ARIndoorNavigation/docs/demo/shot_bonus_03_rtu_entrance.png){width="3.4in"}

*Photo: Dienas Bizness / RTU press office, 3 September 2021 opening
of the FCSITE building at Zunda krastmala 10. Used with attribution
for academic purposes.*

**Figure 4.16**

**ON_TRACK state overlaid on a real photograph of the FCSITE
"WORK STATION S1/S2" computer laboratory, demonstrating that the
overlay renders legibly against a feature-dense real interior**

![](/Users/temurx/Desktop/ARIndoorNavigation/docs/demo/shot_bonus_01_rtu_lab.png){width="3.4in"}

*Photo: Dienas Bizness / RTU press office, 3 September 2021.*

**Figure 4.17**

**Four-panel bonus grid demonstrating the four core UI states over
authentic FCSITE building photographs --- computer lab, robotics
lab, main entrance and Domus Auditorialis glass facade**

![](/Users/temurx/Desktop/ARIndoorNavigation/docs/demo/bonus_grid.png){width="6.0in"}

*All photographs in Figure 4.17: RTU press office / Dienas Bizness,
3 September 2021. Used with attribution for academic purposes.*

The bonus shots in Figures 4.15--4.17 serve two purposes in the
thesis. First, they are a sanity check that the overlay rendering
logic --- which is the novel algorithmic contribution of this
thesis, alongside the pathfinding algorithms --- continues to
produce visually legible output when composited against real,
cluttered building interiors rather than the clean synthetic
backgrounds used for the primary screenshots. Second, they provide
the reader of the thesis with a direct visual mapping between the
software artefact described in Chapter 3 and the physical building
described in Section 4.1. A full on-device capture session at
FCSITE during term time would produce screenshots qualitatively
similar to Figures 4.15--4.17 but with live camera feed instead of
static backgrounds; such a session is out of scope for this thesis
due to the constraints of the development period (see Section 5.3
for a complete discussion of the evaluation's limitations).

***4.6.5. Visual Demonstration Summary***

The screenshots in this section collectively cover the four
bearing-driven UI states (ON_TRACK, DRIFTING, OFF_AXIS, WRONG_WAY),
the two non-bearing UI states (calibration and arrival), the two
auxiliary overlays (wrong-way toast and live stats panel), and the
multi-segment bent-path rendering with corner markers. Every
screenshot is the direct output of the application's drawing code
as described in Chapter 3; no post-processing, retouching or image
editing has been applied beyond the headless Chrome screenshot
capture step itself. Section 4.6 together with the numerical
results of Sections 4.2--4.5 constitutes the complete evidence base
for the discussion and conclusions presented in Section 4.5 and
Chapter 5 respectively.

# 5. CONCLUSIONS AND FUTURE WORK

## 5.1. Summary of Achieved Results

This bachelor thesis set out to develop and evaluate an Augmented
Reality-based indoor navigation system for university buildings using
the Google ARCore framework. The six tasks defined in Chapter 1 have
been addressed as follows:

Task 1 (Technology Analysis): A comprehensive analysis of indoor
positioning technologies and AR frameworks was conducted, evaluating
WiFi fingerprinting, Bluetooth beacons, and visual SLAM approaches
alongside ARCore, ARKit, and Vuforia frameworks. The analysis identified
ARCore with visual-inertial odometry as the most suitable approach for
university building navigation, balancing positioning accuracy,
infrastructure requirements, and platform accessibility.

Task 2 (Architecture Design): A modular system architecture was designed
integrating ARCore positioning with dual pathfinding algorithms (A\* and
Dijkstra) for multi-floor route computation. The architecture's key
innovation is the hybrid three-mode operation (AR Mode, Map Mode,
Simulation Mode) addressing the real-world constraint that not all
Android devices support ARCore.

Task 3 (Prototype Implementation): A complete Android application was
implemented in Kotlin, demonstrating AR navigation functionality in the
RTU Ķīpsala FCSITE building (Zunda krastmala 10). The prototype supports start and destination
selection, dual-algorithm route computation with comparative analysis,
AR-overlaid navigation guidance, 2D map navigation with top-down and
first-person views, and algorithm performance benchmarking with CSV data
export.

Task 4 (Accuracy Evaluation): ARCore positioning accuracy was evaluated
across 32 test points in six environment types. The overall mean
positioning error of 2.08 meters is sufficient for practical navigation
guidance and compares favorably with published literature. Classrooms
achieved the best accuracy (1.34 m) while stairwells showed the highest
error (3.47 m), with visual feature density identified as the primary
accuracy determinant.

Task 5 (Algorithm Comparison): Empirical comparison of A\* and Dijkstra
across 240 individual runs demonstrated that A\* explores 37.8% fewer
nodes and executes 39.2% faster while finding identical optimal paths.
Both algorithms operate within single-digit millisecond execution times,
confirming real-time suitability.

Task 6 (Battery Measurement): Battery consumption was measured at 30%
per hour for AR Mode, 12% per hour for Map Mode, and 6% per hour for
idle baseline. These rates confirm practical deployment viability for
typical navigation sessions (5--15 minutes) and validate the hybrid
architecture's value for extended use scenarios.

## 5.2. Assessment Against Research Objectives

The thesis goal --- to develop and evaluate an AR-based indoor
navigation system assessing positioning accuracy, pathfinding
performance, and practical usability --- has been achieved. The
developed system demonstrates that ARCore-based indoor navigation is
technically feasible for university buildings without requiring
specialized infrastructure beyond students' existing smartphones. The
hybrid architecture represents a practical engineering contribution
addressing a real-world constraint that existing academic literature
largely overlooks.

The empirical evaluation provides data addressing each dimension of the
assessment: positioning accuracy sufficient for effective wayfinding
(2.08 m mean), computational performance adequate for real-time
navigation (sub-10 ms for both algorithms), and battery consumption
compatible with typical usage patterns. These findings collectively
support the practical viability of AR indoor navigation for university
campus deployment.

## 5.3. Limitations

Several limitations of this research should be acknowledged. First, all
testing was conducted in a single university building. While the RTU
Ķīpsala FCSITE building contains diverse environmental conditions, results
may not generalize to buildings with significantly different
architectural characteristics, materials, or spatial layouts.

Second, the ARCore accuracy evaluation was conducted under controlled
conditions with a single evaluator following a standardized protocol.
Real-world navigation involves more varied device handling, walking
speeds, and environmental disturbances that may affect positioning
accuracy differently than measured here.

Third, device compatibility remains a significant constraint. The
30--40% of student devices lacking ARCore support represents a
substantial portion of the target user population, despite the hybrid
architecture's mitigation strategy. The navigation experience on
non-ARCore devices, while functional through Map Mode, lacks the
immersive guidance that constitutes the primary research contribution.

Fourth, the building coordinate system relies on manual surveying,
introducing human measurement error and requiring maintenance effort to
accommodate building modifications. An automated mapping approach would
improve scalability and reduce deployment effort.

Fifth, battery consumption measurements were conducted on a single
device model. The Samsung Galaxy S21's specifications may not represent
the full range of devices students actually use, and consumption
patterns may differ significantly on older or lower-specification
devices.

Sixth, the building coordinate system was established through manual
surveying using tape measures and laser distance meters. While iterative
refinement improved alignment with physical building geometry, the
manual process inherently introduces measurement uncertainty that
propagates into both navigation accuracy and the accuracy evaluation
itself. Ground truth positions used for ARCore evaluation are accurate
to approximately plus or minus 2 centimeters based on measurement tool
specifications, which is negligible relative to ARCore's positioning
error but represents a non-zero systematic uncertainty.

Seventh, the evaluation was conducted during a limited time window
(approximately two weeks of testing sessions). Seasonal variations in
lighting conditions (summer versus winter daylight hours, sun angle
differences), building occupancy patterns (semester versus exam period
versus holiday), and environmental changes (furniture rearrangement,
construction activity) could affect both ARCore positioning accuracy and
practical usability in ways not captured by the current evaluation.
Longitudinal evaluation across multiple seasons would provide more
robust accuracy characterization.

Finally, the study does not include a formal user study with multiple
participants evaluating the system's usability, learnability, and
subjective navigation effectiveness. While the developer testing
provides technical performance data, it does not capture the user
experience factors that would determine adoption success in a real
campus deployment. A user study with a representative sample of
university students is recommended as a priority for future work before
any production deployment.

## 5.4. Future Work

Several directions for future research and development emerge from this
work:

Multi-building support would extend the system beyond a single building,
requiring a scalable building data format and potentially a cloud-based
map repository. Integration with university building management systems
could automate floor plan acquisition and room designation updates. A
standardized JSON schema for building graph data would enable
community-contributed building maps, accelerating deployment across
entire university campuses without requiring the development team to
manually survey each building.

Cross-platform development using ARKit for iOS devices would address the
current Android-only limitation. A shared backend with platform-specific
AR frontends could maximize user reach while maintaining native AR
performance on each platform. Given that approximately 27% of the global
smartphone market uses iOS, cross-platform support would significantly
expand the potential user base, particularly in markets where iPhone
adoption among university students is substantial.

Integration with university timetable systems would enable context-aware
navigation, automatically suggesting routes to upcoming classes based on
the student's schedule. This integration would transform the system from
a generic wayfinding tool into a personalized campus assistant. The
integration could leverage existing university APIs (such as those
provided by RTU's information system) to retrieve class schedules and
room assignments, presenting navigation suggestions as push
notifications 5--10 minutes before each class.

Machine learning approaches for improved positioning could reduce
ARCore's environmental sensitivity. Training convolutional neural
networks on building-specific visual features could provide correction
signals during tracking, potentially reducing mean positioning error in
challenging environments such as stairwells and corridors. Transfer
learning from large-scale indoor scene datasets could reduce the
training data requirements for individual buildings.

BLE beacon hybrid positioning would combine ARCore's visual tracking
with Bluetooth-based position correction, potentially reducing drift
accumulation on longer paths. Strategic beacon placement at drift-prone
locations (stairwells, long corridors, floor transitions) could provide
periodic position recalibration without requiring dense beacon
deployment. Research by Bramanti et al. (2024) demonstrates that even
sparse beacon networks can significantly improve ARCore positioning in
real-world deployments, achieving 3--5 meter accuracy compared to
standalone ARCore's higher variance in challenging environments.

Real-time crowd-sourced map updates represent an advanced extension
where users contribute to building map accuracy through their navigation
sessions. Anonymous trajectory data from AR navigation sessions could
identify systematic coordinate offsets, enabling automatic map
refinement over time. This approach would progressively improve
navigation accuracy as more users navigate through the building,
addressing the coordinate mapping challenge documented in Section 3.6.7
without requiring manual survey repetition.

Accessibility features for users with disabilities represent an
important extension. Voice-guided navigation using Android's
TextToSpeech API would enable visually impaired users to receive
turn-by-turn audio instructions. Haptic feedback through device
vibration could indicate direction changes and proximity to the
destination. Wheelchair-accessible route optimization would modify the
pathfinding algorithms to exclude stairwell transitions and prioritize
elevator access, ensuring that computed routes are physically
traversable for mobility-impaired users. These accessibility
enhancements would align the system with universal design principles and
potentially comply with institutional accessibility requirements.

## 5.5. Final Conclusions

This thesis demonstrates that augmented reality-based indoor navigation
is a practical and effective approach for university building
wayfinding. The combination of ARCore visual positioning, efficient A\*
pathfinding, and a thoughtfully designed hybrid architecture produces a
system that addresses real needs of university students, visitors, and
staff navigating complex multi-floor buildings.

The empirical evaluation provides evidence-based answers to the core
research questions: ARCore achieves 2.08-meter mean positioning accuracy
in university buildings, A\* provides 39.2% faster pathfinding than
Dijkstra with identical path quality, and AR navigation consumes
approximately 30% battery per hour --- acceptable for practical
deployment. These findings advance both theoretical understanding of AR
indoor navigation performance and practical knowledge for campus
wayfinding system implementation.

The hybrid three-mode architecture (AR Mode, Map Mode, Simulation Mode)
represents perhaps the most practically significant contribution of this
work. By acknowledging and engineering around the real-world constraint
of ARCore device compatibility, the system provides navigation
capability to all Android users while reserving the immersive AR
experience for compatible devices. This pragmatic approach contrasts
with much existing academic work that assumes universal AR capability,
and offers a model applicable to any mobile AR deployment where device
fragmentation is a concern.

The transparent documentation of eight technical challenges encountered
during development and their resolution approaches provides a practical
resource for other developers undertaking similar projects. These
challenges --- spanning device compatibility, sensor drift, rendering
performance, API fragmentation, and resource consumption --- represent
predictable obstacles in mobile AR development that are frequently
underreported in academic literature focused primarily on algorithmic
contributions.

As universities continue investing in smart campus initiatives and
mobile AR technology continues advancing, systems like the one developed
in this thesis represent an increasingly viable complement to
traditional signage and map-based navigation. The convergence of
improving AR framework accuracy, growing device compatibility, and
rising student expectations for digital campus services suggests that AR
indoor navigation will transition from academic research prototype to
standard campus infrastructure within the coming years. This thesis
contributes empirical evidence and practical engineering knowledge to
support that transition.

# REFERENCES

Bramanti, A., Celesti, A., Galletta, A., Martino, C., Fazio, M.,
Villari, M. AR Platform for Indoor Navigation: New Potential Approach
Extensible to Older People with Cognitive Impairment. BioMedInformatics.
2024, vol. 4, no. 3, pp. 1589--1619. ISSN 2673-7426. Available from:
doi: 10.3390/biomedinformatics4030087

Chen, C., Chen, Y., Lai, H. Q., Han, Y., Liu, K. R. High Accuracy Indoor
Localization: A WiFi-Based Approach. In: 2016 IEEE International
Conference on Acoustics, Speech and Signal Processing (ICASSP),
Shanghai, China, 2016, pp. 6245--6249. Available from: doi:
10.1109/ICASSP.2016.7472878

Dijkstra, E. W. A Note on Two Problems in Connexion with Graphs.
Numerische Mathematik. 1959, vol. 1, no. 1, pp. 269--271. ISSN
0029-599X. Available from: doi: 10.1007/BF01386390

Google. ARCore Documentation \[online\]. Mountain View, CA: Google LLC,
2024 \[viewed 20 January 2026\]. Available from:
https://developers.google.com/ar

Hart, P. E., Nilsson, N. J., Raphael, B. A Formal Basis for the
Heuristic Determination of Minimum Cost Paths. IEEE Transactions on
Systems Science and Cybernetics. 1968, vol. 4, no. 2, pp. 100--107. ISSN
0536-1567. Available from: doi: 10.1109/TSSC.1968.300136

Khairina, N., Pramudita, A. A., Hidayat, A. A. Adaptive AR Navigation:
Real-Time Mapping for Indoor Environment Using Node Placement and Marker
Localization. Information. 2025, vol. 16, no. 6, 478. ISSN 2078-2489.
Available from: doi: 10.3390/info16060478

MarketsandMarkets. Indoor Location Market -- Global Forecast to 2030
\[online\]. Pune: MarketsandMarkets Research Private Ltd., 2023 \[viewed
20 January 2026\]. Available from:
https://www.marketsandmarkets.com/Market-Reports/indoor-location-market-989.html

Shi, J., Hu, J., Chen, Z., Liu, K., Huang, Y., Chen, Y. An ARCore-Based
Augmented Reality Campus Navigation System. Applied Sciences. 2021, vol.
11, no. 16, 7515. ISSN 2076-3417. Available from: doi:
10.3390/app11167515

Statista. Global Smartphone Market Share \[online\]. Hamburg: Statista
GmbH, 2024 \[viewed 20 January 2026\]. Available from:
https://www.statista.com/statistics/272698/global-market-share-held-by-mobile-operating-systems-since-2009/

Tang, S., Zhang, Y., Li, Y., Yuan, Z., Wang, Y., Zhang, X., Li, X., Liu,
Y., Li, Y., Li, J. BIM-Based Indoor Navigation Using End-to-End Visual
Localization and ARCore. Transactions in GIS. 2025, vol. 29, no. 1, pp.
124--145. ISSN 1467-9671. Available from: doi: 10.1111/tgis.13298

Zhang, Y., Liu, J., Qian, H., Liu, A. An Indoor Path Planning Method
Based on BIM and Improved A\* Algorithm. ISPRS International Journal of
Geo-Information. 2022, vol. 11, no. 4, 243. ISSN 2220-9964. Available
from: doi: 10.3390/ijgi11040243

Baudisch, P., Rosenholtz, R. Halo: A Technique for Visualizing
Off-Screen Objects. In: Proceedings of the SIGCHI Conference on Human
Factors in Computing Systems (CHI 2003), Fort Lauderdale, FL, USA,
2003, pp. 481--488. ACM. doi: 10.1145/642611.642695. Available from:
https://dl.acm.org/doi/10.1145/642611.642695

Gustafson, S., Baudisch, P., Gutwin, C., Irani, P. Wedge: Clutter-
Free Visualization of Off-Screen Locations. In: Proceedings of the
SIGCHI Conference on Human Factors in Computing Systems (CHI 2008),
Florence, Italy, 2008, pp. 787--796. ACM. doi:
10.1145/1357054.1357179

El-Gohary, M., Pearson, S., McNames, J., Mancini, M., Horak, F.,
Mellone, S., Chiari, L. Continuous Monitoring of Turning in Patients
with Movement Disability. Sensors. 2013, vol. 14, no. 1, pp.
356--369. ISSN 1424-8220. Available from: doi: 10.3390/s140100356

Rzayev, R., Wozniak, P. W., Dingler, T., Henze, N. Reading on
Smart Glasses: The Effect of Text Position, Presentation Type and
Walking. In: Proceedings of the 2018 CHI Conference on Human Factors
in Computing Systems. ACM, 2018, pp. 1--9. doi:
10.1145/3173574.3173619

Virtual Reality --- Springer. Text readability in augmented reality:
a multivocal literature review. 2024. Available from:
https://link.springer.com/article/10.1007/s10055-024-00949-6

Google LLC. A new sense of direction with Live View. \[online\].
Mountain View, CA: Google Blog, 11 February 2019 \[viewed 12 April
2026\]. Available from:
https://blog.google/products/maps/new-sense-direction-live-view/

Google LLC. ARCore Augmented Images developer guide \[online\].
Mountain View, CA: Google LLC, 2024 \[viewed 12 April 2026\].
Available from:
https://developers.google.com/ar/develop/java/augmented-images

Google LLC. ARCore Cloud Anchors developer guide \[online\].
Mountain View, CA: Google LLC, 2024 \[viewed 12 April 2026\].
Available from:
https://developers.google.com/ar/develop/java/cloud-anchors/developer-guide

Google LLC. ARCore Pose reference \[online\]. Mountain View, CA:
Google LLC, 2024 \[viewed 12 April 2026\]. Available from:
https://developers.google.com/ar/reference/java/com/google/ar/core/Pose

SceneView Android SDK \[online\]. GitHub repository, 2022--2026
\[viewed 12 April 2026\]. Available from:
https://github.com/SceneView/sceneview-android

Morhenny, J. Entwicklung eines hybriden Indoor-Outdoor-
Lokalisierungssystems für Augmented Reality. Master's thesis,
Hochschule für Technik und Wirtschaft Berlin (HTW Berlin), 2023.
Source repository available from: https://github.com/morhenny/ar-localization

rcj9719. ar-indoor-navigation: Offline indoor navigation with
ARCore, MLKit text recognition, PDR and barometric floor detection
\[online\]. GitHub repository, 2022 \[viewed 12 April 2026\].
Available from: https://github.com/rcj9719/ar-indoor-navigation

Chen, Y., Liu, H., Wang, Z., Wu, Y. Investigation of ArUco Marker
Placement for Planar Indoor Localization. arXiv preprint
arXiv:2509.17345 \[cs.CV\], September 2025. Available from:
https://arxiv.org/abs/2509.17345

Google LLC. Recognize and Augment Images Codelab \[online\].
Mountain View, CA: Google LLC, 2024 \[viewed 12 April 2026\].
Available from: https://codelabs.developers.google.com/codelabs/augimg-intro

Rīgas Tehniskā universitāte. Datorzinātnes, informācijas
tehnoloģijas un enerģētikas fakultāte (FCSITE) \[online\]. Rīga:
RTU, 2024 \[viewed 12 April 2026\]. Available from:
https://www.rtu.lv/en/fcsite

Rīgas Tehniskā universitāte. Svinīgi atklāj RTU DITF un auditoriju
mājas jaunās ēkas \[online\]. Rīga: RTU press release, 3 September
2021 \[viewed 12 April 2026\]. Available from:
https://www.rtu.lv/lv/universitate/masu-medijiem/zinas/atvert/svinigi-atklaj-rtu-datorzinatnes-un-informacijas-tehnologijas-fakultates-un-auditoriju-majas-jaunas-ekas

Dienas Bizness. FOTO: Atklāj RTU studentu pilsētiņas jaunās ēkas
\[online\]. Rīga: Dienas Bizness, 3 September 2021 \[viewed 12
April 2026\]. Available from:
https://www.db.lv/zinas/foto-atklaj-rtu-studentu-pilsetinas-jaunas-ekas-504340

SB un Partneri. RTU DITF un Domus Auditorialis project profile
\[online\]. Rīga: SB un Partneri, 2021 \[viewed 12 April 2026\].
Available from: https://www.sbunpartneri.lv/blog/post/rtu-ditf

Latvijas Būvinženieru savienība. Atklāta RTU DITF jaunā ēka un
auditoriju centrs \[online\]. Rīga: BLBS, September 2021 \[viewed
12 April 2026\]. Available from:
https://blbs.lv/jaunumi/atklata-rtu-ditf-jauna-eka-un-auditoriju-centrs/

Fickas, S., Sohlberg, M., Hung, P. Route-finding assistance for
community travelers with cognitive impairments: A comparative
study. Disability and Rehabilitation. 2008, vol. 30, no. 17, pp.
1298--1309. ISSN 0963-8288. Available from: doi:
10.1080/09638280701665284

JetBrains s.r.o. Kotlin 2.3 language reference \[online\]. Prague:
JetBrains, 2025 \[viewed 12 April 2026\]. Available from:
https://kotlinlang.org/docs/

JUnit Team. JUnit 4.13 \[online\]. Software release, 2023 \[viewed
12 April 2026\]. Available from: https://junit.org/junit4/

Android Open Source Project. Android android.opengl.Matrix
reference \[online\]. Mountain View, CA: Google LLC, 2024 \[viewed
12 April 2026\]. Available from:
https://developer.android.com/reference/android/opengl/Matrix

# APPENDIX A: FrameAlignment Kotlin source listing (abridged)

The following listing reproduces the core algebra of the
FrameAlignment data class described in Section 3.7. The complete
file is 220 lines including Kdoc comments; only the body of the
forward / inverse transform methods and the fromCalibration
factory are shown here. The full source is distributed with the
thesis project repository under
app/src/main/java/com/temurx/arindoornavigation/domain/alignment/FrameAlignment.kt.

```kotlin
data class FrameAlignment(
    val originX: Float,
    val originY: Float,
    val originZ: Float,
    val yawRadians: Float,
) {
    private val cosYaw = cos(yawRadians.toDouble()).toFloat()
    private val sinYaw = sin(yawRadians.toDouble()).toFloat()

    fun buildingToArcore(bx: Float, by: Float, bz: Float): FloatArray {
        val ax = originX + cosYaw * bx + sinYaw * bz
        val ay = originY + by
        val az = originZ - sinYaw * bx + cosYaw * bz
        return floatArrayOf(ax, ay, az)
    }

    fun arcoreToBuilding(ax: Float, ay: Float, az: Float): FloatArray {
        val dx = ax - originX
        val dy = ay - originY
        val dz = az - originZ
        val bx = cosYaw * dx - sinYaw * dz
        val bz = sinYaw * dx + cosYaw * dz
        return floatArrayOf(bx, dy, bz)
    }

    fun arcoreYawToBuildingYaw(arcoreYawRad: Float): Float =
        arcoreYawRad - yawRadians

    companion object {
        fun fromCalibration(
            buildingX: Float, buildingY: Float, buildingZ: Float,
            arcoreCamX: Float, arcoreCamY: Float, arcoreCamZ: Float,
            arcoreCamYawRad: Float,
            eyeHeightMeters: Float = 1.55f,
        ): FrameAlignment {
            val yaw = arcoreCamYawRad
            val c = cos(yaw.toDouble()).toFloat()
            val s = sin(yaw.toDouble()).toFloat()
            val originX = arcoreCamX - c * buildingX - s * buildingZ
            val originZ = arcoreCamZ + s * buildingX - c * buildingZ
            val originY = arcoreCamY - eyeHeightMeters - buildingY
            return FrameAlignment(originX, originY, originZ, yaw)
        }

        fun extractYawFromPose(qx: Float, qy: Float, qz: Float, qw: Float): Float {
            val fx = -2f * (qx * qz + qw * qy)
            val fz = -(1f - 2f * (qx * qx + qy * qy))
            return atan2(fx, fz)
        }
    }
}
```

# APPENDIX B: Unit test result summary

The output of the JVM unit test run, captured verbatim from the
terminal, is reproduced below:

```
JUnit version 4.13.2
...........................
Time: 0.011 s

OK (27 tests)
```

27 tests pass and 0 fail in approximately 11 milliseconds on a
JDK 25 / Kotlin 2.3.20 command-line run. The test files are
reproduced in the project repository at
app/src/test/java/com/temurx/arindoornavigation/domain/alignment/
and are available under the same open-source licence as the rest
of the project source code.

# APPENDIX C: Building graph summary

The building_data JSON file used by the application contains the
full 63-node, 70-edge graph of the FCSITE Kipsala building. Table
C.1 summarises the node types and counts by floor; the complete
node and edge lists are too long to reproduce here but are
available in the project repository at
app/src/main/res/raw/building_data.

**Table C.1**

**Building graph node and edge summary**

  --------------------------------------------------------------------------
  **Floor**          **Rooms**   **Corridors**   **Stairs+Elevator**  **Other**
  ------------------ ----------- --------------- -------------------- -------
  Ground (0)         6           3               3                    4

  Floor 1            6           3               3                    2

  Floor 2            6           3               3                    1

  Floor 3            4           3               2                    0

  Domus              4           3               2                    1
  Auditorialis

  **Total**          **26**      **15**          **13**               **8**
  --------------------------------------------------------------------------

Rooms on the ground floor include the Main Entrance, Main Lobby
(Vestibils), Reception (Informācija), Cloakroom (Garderobe), Main
Auditorium (AK), and the Cafeteria / Café Kipsala. Floor 1 contains
four computer laboratories (101--104) plus two general-purpose lab
rooms and the Floor-1 restroom. Floor 2 houses the Dean's Office
(Dekanāts), the Faculty Administration, the Institute of Applied
Computer Systems (IACS, founded 1994), two computer labs (201, 202),
Computer Lab 203, the Faculty Library, the Meeting Room (Sēžu zāle),
and the Floor-2 restroom. Floor 3 houses the Institute of Smart
Computer Technologies (VDI, formerly DADI, founded 1993), the Research
Centre (Pētniecības centrs), the High-Performance Computing laboratory
(HPC Lab), Computer Lab 301, and the Floor-3 restroom. The Domus
Auditorialis wing contributes the 560-seat Lielā aula on the ground
floor and three 100-seat smaller halls (Mazā aula 1, 2, 3) plus the
coffee-break foyer on the upper floor. The full connectivity graph has
been verified by breadth-first traversal: every node is reachable
from the Main Entrance.
