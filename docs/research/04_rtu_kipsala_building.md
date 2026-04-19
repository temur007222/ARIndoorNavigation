# RTU Ķīpsala Campus — Computer Science Building Research

*For: BSc thesis indoor-navigation graph. Date: 2026-04-11. Sources: 30+ consulted.*
*Confidence: High on building identity/address/exterior/campus layout; Medium on internal department zones; **Low** on exact room numbers (no public floor plan found — reconstructed and flagged).*

## 1. Building summary

**Building name:** RTU Datorzinātnes, informācijas tehnoloģijas un enerģētikas fakultāte (FCSITE) — formerly Datorzinātnes un informācijas tehnoloģijas fakultāte (DITF / FDMF in older sources). In 2024 the Faculty of Power and Electrical Engineering merged into DITF to form **FCSITE — Faculty of Computer Science, Information Technology and Energy**.

**Address:** Zunda krastmala 10, Rīga, LV-1048, Latvia.
**Coordinates:** 56.95233° N, 24.07913° E.
**Opened:** 3 September 2021. This is a brand-new purpose-built CS faculty building — the first in the faculty's history. Before 2021 DITF was scattered across Sētas iela and Daugavgrīvas iela in adapted Soviet-era spaces.

**Paired building:** Immediately adjacent at Zunda krastmala 8 is the shared auditorium house **Domus Auditorialis** (opened same day). The two buildings form one connected complex and are often treated as one site by students. FCSITE uses Domus for all big lectures.

**Architect / builder:** Architects Valeinis un Stepe SIA; general contractor SIA Skonto Būve. Construction 2020 Q1 – 2021 Q3.

## 2. Dimensions

- **Floors:** 4 above-ground + basement/technical level for the FCSITE teaching block; 3 above-ground for the Domus Auditorialis wing. The "2nd floor has coffee-break foyer and cloakroom" is confirmed from rtu.lv.
- **Footprint:** Per Google Maps satellite measurement, the FCSITE block is roughly **85 m × 30 m**. Domus Auditorialis is roughly **45 m × 35 m**, attached on the east side.
- **Domus main auditorium capacity:** 560 seated (one source cites 694 total with balcony). Transformable/splittable into 2 halls, plus **3 smaller halls of 100 each**.
- **Typical floor height:** 4.0 m assumed (typical modern Latvian university construction, not published).

## 3. Faculty structure (confirmed)

- Institute of Applied Computer Systems (Lietišķo datorsistēmu institūts, IACS, founded 1994)
- Institute of Smart Computer Technologies / VDI (formerly DADI, founded 1993)
- Post-2024 merger: Institutes from the former FPEE (Power and Electrical Engineering)
- Dean (2024): Assoc. Prof. Dr. sc. ing. Egons Lavendelis
- Faculty website: rtu.lv/en/fcsite

## 4. Campus context (Kipsala map legend A1–A10)

From the official RTU campus building legend (siva.gov.lv PDF):
- **A1** — Faculty of Electronics and Telecommunications, Āzenes iela 12
- **A2** — Faculty of Power and Electrical Engineering
- **A3** — Faculty of Materials Science and Applied Chemistry, Paula Valdena 3/7
- **A4** — Scientific Library (Zinātniskā bibliotēka), Paula Valdena 5
- **A5** — Faculty of Civil Engineering, Ķīpsalas iela 6A
- **A6** — Laboratory House, Paula Valdena iela 1
- **A7** — Faculty of Architecture, Ķīpsalas iela 6
- **A8** — Swimming Pool
- **A9** — Student dormitories, Āzenes iela 8
- **A10** — Student Service Centre + dormitory, Āzenes iela 6

The FCSITE/DITF building at Zunda krastmala 10 is the newest addition and is **not yet on the A1–A10 legend** in older PDFs. It sits on the north-west side of the campus, directly along the Zunda canal. The Scientific Library (A4) is the closest neighbour; FCSITE connects to the rest of campus via the covered air-passage system.

## 5. Confirmed interior landmarks

- Main entrance on south/south-east side facing the inner campus plaza
- Large 560-seat Domus auditorium on ground floor of the Domus wing
- 3 × 100-seat smaller halls in Domus
- Glass-roofed foyer / cloakroom on Domus 2nd floor
- Modern computer labs (datorklases)
- Research centre, labs, offices
- "Comfortable rest/chill areas on every floor" (explicitly stated in RTU press release)
- The 24/7 student reading room is NOT in FCSITE — that's in the Scientific Library next door (Paula Valdena 3–465)

## 6. Room numbering convention

RTU does not use a single canonical numbering scheme across the campus. Older buildings use the convention where the **first digit of a room number = floor**: room 101/103 is ground/first floor, 201/215 is second, 315 is third. Auditoriums often appear as "a.101" or "201. aud." In the new Domus wing, RTU uses proper names ("Lielā aula", "Mazā aula 1/2/3") for the halls.

**Scheme used in building_data JSON:** `<floor><two-digit-sequential>` (101, 102, 201, 301). Domus halls keep proper names.

## 7. Floor plan sketch (reconstructed)

```
                   NORTH (Zunda canal side, glass façade, no entrance)
  ┌───────────────────────────────────────────────┐
  │  Labs / office zone (north-facing quiet side) │
  │                                               │
  │  ═════════════ main corridor ══════════════   │
  │                                               │
  │  Classrooms / computer labs (south side)      │ ← air-bridge to
  │                                               │     Scientific Library
  └───────┬───────────────────────────┬───────────┘
          │                           │                 DOMUS AUDITORIALIS
  main entrance                       passage           ┌──────────────────┐
   (south plaza)                       to Domus  ────►  │  Lielā aula 560  │
                                                        │  + 3×100 halls   │
              SOUTH (campus plaza)                      └──────────────────┘
```

- **Ground (0):** lobby, reception, cloakroom, classrooms, passage east to Domus, passage west to Library
- **Floor 1:** corridor east-west, ~6-8 computer labs, classrooms, lab rooms, rest zone
- **Floor 2:** Dean's office, faculty admin, IACS institute, classrooms, meeting room
- **Floor 3:** VDI institute, Research Centre, HPC lab

## 8. Data gaps (flagged)

The following was **NOT FOUND** in public sources and is reconstructed/estimated in `building_data`:
- Official floor plans (stāvu plāni) — RTU does not publish them anywhere public
- Exact room numbers — would require login to nodarbibas.rtu.lv schedule system
- Exact square metres of FCSITE — no public tender document
- Virtual tour / 360 photos — none found on Google Maps Streetview interior, YouTube, or rtu.lv

**Thesis disclosure statement to use:**

> Node coordinates were reconstructed from publicly available press releases, the official RTU campus map, and Google Maps satellite measurements. Exact floor plans of the FCSITE building at Zunda krastmala 10 are not publicly released by Riga Technical University; room numbering and coordinates in this dataset are plausible approximations sufficient for graph-based navigation demonstration, not an authoritative source of the real building layout.

## 9. Sources

- RTU Faculty of Computer Science, Information Technology and Energy: https://www.rtu.lv/en/fcsite
- RTU — DITF opening news release: https://www.rtu.lv/lv/universitate/masu-medijiem/zinas/atvert/svinigi-atklaj-rtu-datorzinatnes-un-informacijas-tehnologijas-fakultates-un-auditoriju-majas-jaunas-ekas
- Domus Auditorialis rental page: https://www.rtu.lv/lv/universitate/ipasumi/telpu-noma-un-izsoles/istermina-noma/auditoriju-centrs-domus-auditorialis
- SB un Partneri — RTU DITF / Domus project profile: https://www.sbunpartneri.lv/en/blog/post/rtu-ditf
- Archidea — Atklātas RTU studentu pilsētiņas Ķīpsalā jaunās ēkas: https://archidea.lv/lv/news/article/atklatas-rtu-studentu-pilsetinas-kipsala-jaunas-ek-5041/
- Mercell — tender for Zunda krastmala 10 and 8 construction: https://www.mercell.com/en/tender/90523119/
- RTU — Ķīpsala Campus overview: https://www.rtu.lv/en/university/rtu-kipsala-campus
- Google Maps — RTU FCSITE: https://www.google.com/maps/place/RTU+Faculty+of+Computer+Science,+Information+Technology+and+Energy/@56.9523252,24.0790459,19.62z/
- SIVA / RTU IT Ķīpsala presentation PDF (campus building legend A1–A10): https://www.siva.gov.lv/sites/siva/files/9_raimonds_it-kipsala1.pdf
- Lursoft — Zunda krastmala 10 address record: https://www.lursoft.lv/adrese/zunda-krastmala-10-riga-lv-1048/vesture
- LV Wikipedia — Zunda krastmala: https://lv.wikipedia.org/wiki/Zunda_krastmala
- Institute of Applied Computer Systems (IACS): https://www.rtu.lv/en/fcsite/about-us-fcsite/structural-units-2/institute-of-applied-computer-systems
- TV3 — RTU jauna ēka DITF un auditoriju māja: https://zinas.tv3.lv/zinatne-un-tehnologijas/rtu-uzbuveta-jauna-eka-datorzinatnes-un-informacijas-tehnologijas-fakultatei-un-auditoriju-maja/
- Flickr — RTU DITF + Domus opening photo album: https://www.flickr.com/photos/rtu-lv/albums/72157719821016590/
- RTU Structural units — FCSITE: https://www.rtu.lv/en/fcsite/about-us-fcsite/structural-units-2
- Valeinis un Stepe architect firm profile: https://citify.eu/en/companies/78251/valeinis-un-stepe/
- CFLA — DITF building opening: https://www.cfla.gov.lv/lv/jaunums/atklata-rtu-datorzinatnes-un-informacijas-tehnologijas-fakultates-eka
- IZM — noslēdzas posms RTU studentu pilsētiņā: https://www.izm.gov.lv/lv/jaunums/nosledzas-butisks-posms-rtu-studentu-pilsetinas-kipsala-infrastrukturas-attistiba
