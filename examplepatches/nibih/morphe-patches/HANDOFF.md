# Handoff Snapshot — `v1.13.0` (`5ccabbf`)

## Current State

- **Latest published release:** `v1.13.0` (`patches-1.13.0.mpp`, 306,917 bytes)
- **GitHub Actions Release run:** `49979553226` (commit `457a8c0`, release commit `5ccabbf`) — `success` (`exit code 0`, `Release` + `Attest` in 2m2s)
- **Working tree:** Clean on `main` (synced with `origin/main`).
- **Target APKs:**
  - Clue `282.0` (`com.clue.android`)
  - MovingLife `5.13.1` (`com.moving.movinglife`)

## What Was Shipped in `v1.13.0`

**MovingLife Body Composition Companion** (100% focused on body composition while keeping MovingLife's BLE/Wi-Fi drivers and GreenDAO SQLite DBs untouched):

- **UI & Android 16 ergonomics (`MovingLifeFitnessLab.java`, `MovingLifeLabCanvas.java`, `MovingLifeThemeEngine.java`):**
  - 4-tab Material 3 shell: `Today`, `Trends`, `Body`, `Goals` with custom Canvas `NavIconView` icons, active tonal pill, `WindowInsets` top/bottom clearance, and `Window.Callback` Back-gesture handling (`Trends/Body/Goals -> Today`, `Native View -> Today`, `Today -> Exit`).
  - Auto Light / Material Dark / AMOLED tonal palette + 5 accents (Health Teal, Sage Emerald, Ocean Blue, Warm Coral, Soft Violet) with WCAG AA muted contrast.
  - Top-right Google-style Profile Avatar opening the **Account & Companion** sheet (household profiles, scale pairing, unclaimed readings, in-app `Widget style defaults`, `Open MovingLife native view`, theme/accent/units `kg/cm` ↔ `lb/in/ft'in"`, full-name 2-col BMR/Activity cards, DEXA offset slider with sign example, `Cancel`/`Apply`).
  - Bottom-right `+ Weigh in` Extended FAB on `Today`; focused single-card Welcome state when DB has no weigh-ins.
  - Tappable Metric Detail sheets with `RangeMeterView` (Healthy Range bar + plain-English guidance).
  - Non-overlapping 2-line legends & normalized segment widths on `FourCompartmentBarView` and `MacroSplitBarView`; `sp` scaling + `contentDescription` on all custom views; tap-to-unpin chart crosshair; keyboard-friendly collapsible Tape Logger (`cm`/`in`); explicit `Date · Weight · Fat · Lean` Check-In History header.
- **Data, Multi-User, Segments & Sync (`MovingLifePrefs.java`, `MovingLifeWidgetBridge.java`, `MovingLifeAccuracyBridge.java`, `MovingLifeHealthConnectBridge.java`, `MovingLifePlansBridge.java`):**
  - Cold-boot 8-electrode segmental muscle/fat + `boneWeight` + `visceralFat` parsing from `SWEIGHT.EXTEND_DATA` JSON.
  - Live `fatOffsetPct` + `bmrFormula` propagation to `KEY_FAT`/`KEY_BMR` and all 180 `WeighInEntry` rows.
  - Multi-user isolation: unfiltered SQLite fallback restricted to single-profile DBs, caches/prefs cleared on profile switch, per-`userId` manual tape & custom goals, active-user guard on DAO `readEntity` publishing.
  - 3s debounce on `bootstrapFromLocalDb(ctx, false)` + single batched history write.
  - Unbiased calendar-day OLS linear regression for goal ETA (`computeEmaEtaDays` / `formatEmaEtaLine`).
  - Health Connect batch `WeightRecord` matching by timestamp (`±120s`) and mass (`±0.6 kg`) + live permission checklist on `Goals`.
- **Widgets (`MovingLifeWeightWidgetProvider.java`, `MovingLifeCompactWidgetProvider.java`, `MovingLifeWidgetConfigActivity.java`, `MovingLifeWidgetsPatch.kt`):**
  - Live accent-synced gradient sparkline, semantic delta colors, `WindowInsets` on configurator, in-app `ml_global_defaults` mode, and `+` quick-weigh button on the full widget.

## Verified vs. Not Verified

- **Verified:**
  - DEX signatures on `MovingLife_5.13.1_APKPure.apk` (`HomeActivity` Back methods, `FourGuideActivity.init()V`, `WeightExtendData` JSON keys, Health Connect record constructors).
  - Static check: 0 `res/values/` writes in `patches/`, 0 banned Java 11+/API 28+ calls in `extensions/`.
  - Isolated pure-Java test harness against real `MovingLifePrefs`, `MovingLifeAccuracyBridge`, `MovingLifeExporter`, `MovingLifeHealthConnectBridge`: **19 passed, 0 failed** (including weekly OLS ETA `20d` exact on `-0.1 kg/day`).
  - GitHub Actions `Release` run `49979553226`: **exit code 0**, published `v1.13.0` (`patches-1.13.0.mpp`).
- **Not verified on a physical Android device:**
  - Patch `MovingLife_5.13.1_APKPure.apk` with `v1.13.0` in Morphe Manager, install on `SM-A065F` (Android 16), and verify:
    1. Bottom nav & edge-to-edge insets + Back gesture from `Trends`/`Body`/`Goals` and Native View.
    2. Tapping `Body Fat` / `Lean Mass` / `Cardiac Index` / `Visceral Fat` for Healthy Range detail sheets.
    3. Cold-boot 8-electrode segmental map & symmetry on `Body`.
    4. Live theme/accent/units/DEXA offset updates from the top-right Profile Avatar sheet.
    5. `Widget style defaults` + `+` quick-weigh on home screen.
    6. Health Connect live weigh-in batch sync with Lean/Bone/Water/BMR permissions granted.

## Next Step

Await physical device testing feedback on `v1.13.0`. Fix any runtime/layout issues reported, expand the isolated pure-Java test harness if adding new pure logic, and release as `fix:`/`feat:` via push to `main`.
