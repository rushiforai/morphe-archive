# PatchLab — YouTube 21.49.124 Test Matrix, Benchmarks & Bugfix Report

## 1. Execution Environment

- **Build & Verification Host:** Google Colab High-RAM CPU (`8 vCPUs AMD EPYC 7B12`, `50 GiB RAM`, `226 GiB Disk`, no GPU), OpenJDK `21.0.13.1`, Android SDK `android-35`, Build Tools `35.0.0`, Morphe Desktop CLI `v2.6.3`, `rea 7.0.0`.
- **Android Cloud Testing Platform:** Limrun Android `15` (SDK `35`, `limdroid_x86_64_only`, `x86_64`), with `MicroG-RE v7.5.0` installed for non-root GmsCore verification.
- **Persistent Storage & Checkpoints:** Google Drive (`MUSIC PRO/PatchLab_YouTube_21.49.124/`).

## 2. Measured Performance Benchmarks (Original vs PatchLab YouTube 21.49.124)

Measured under equivalent conditions on Limrun Android 15 (`android_usea_01m9b6mpmaete8m1bgj5q1edp2`):

| Metric | Original YouTube 21.49.124 | PatchLab YouTube 21.49.124 (All 29 Patches) | Measured Delta |
|---|---:|---:|---:|
| Cold Start Median (3 runs) | `307 ms` | `244 ms` | **`-63 ms` (-20.5%)** |
| Warm Start Median (3 runs) | `41 ms` | `29 ms` | **`-12 ms` (-29.3%)** |
| Janky Frames (`dumpsys gfxinfo`) | `8 / 107` | `7 / 107` | `-1` |
| Initial Memory PSS (Home, post-warmup) | `180,964 KB` | `267,074 KB` | `+86,110 KB` (includes MicroG IPC & 29 active patches + full DEX) |
| Post-Playback / Stability Dwell PSS | — | `495,083 KB` | Stable, `0` OOMs, `3` `onTrimMemory` events handled cleanly |

> **Honest reporting note:** Higher initial PSS on the all-29-patches build reflects active stream spoofing, RYD/SponsorBlock runtime pools, and native UI/audio/AI extension classes loaded in memory; cold start (`-63 ms`) and warm start (`-12 ms`) improved due to startup splash elimination and telemetry pruning.

## 3. Functional & Regression Test Matrix (Limrun Android 15)

| ID | Test Case | Status | Observed Evidence |
|---|---|---|---|
| `T01` | Original YouTube `21.49.124` baseline install & launch | **PASS** | `cold=307ms`, `warm=41ms`, `pss=180964KB` (`01_baseline_orig_home.png`) |
| `T02` | Patched YouTube `21.49.124` (all 29 patches) install & `apksigner` v2 minSdk 32 | **PASS** | `morphe-cli --validate --verify-with-sdk` OK (`56,976` classes across 17 DEX), `apksigner` PASS, `adb install` Success |
| `T03` | Cold start, warm start, Home feed, Premium header logo & Navigation bar | **PASS** | `cold=244ms`, `warm=29ms`, Premium logo rendered, Shorts tab & Create button hidden (`02_patched_home.png`) |
| `T04` | Redesigned Native PatchLab Settings (15 categories + live search + Light/Dark theme) | **PASS** | Entry visible at top of YouTube Settings (`03_yt_settings.png`), native 15-category dialog opens (`ui_01_patchlab_menu_top.png`, `ui_02_patchlab_menu_mid.png`), live search `"Dislike"` filters to all 8 RYD controls (`ui_03_patchlab_menu_search_dislike.png`) |
| `T05` | Video 1 playback (`jNQXAC9IVRw`) + SpoofVideoStreams + Return YouTube Dislike | **PASS** | `VISIONOS_1.06` fetched `42,311B`; live RYD API `likes=20,169,486 | est_dislikes=453,256 (97.8%)` + ratio bar + attribution (`07_video1_ryd_playback.png`) |
| `T06` | Video 2 switch (`aqz-KE-bpKQ`) + RYD stale-free refresh + SponsorBlock | **PASS** | `VISIONOS_1.06` fetched `61,189B`; RYD updated cleanly to `likes=110,717 | est_dislikes=18,722 (85.5%)`; original YouTube like/dislike buttons intact; SponsorBlock loaded `1` segment with 0 SSL errors (`08_video2_switched_ryd.png`) |
| `T07` | Landscape ↔ Portrait rotation during active playback | **PASS** | Zero crashes; smooth orientation transition (`09_video2_landscape.png`) |
| `T08` | Picture-in-Picture (PiP) & Background playback survival | **PASS** | Floating PiP mini-window active over home screen (`10_pip_background.png`); `Background` settings unlocked |
| `T09` | Extended playback dwell & Crash Diagnostics | **PASS** | `0` FATAL exceptions, `0` ANRs, `healthy=True`, `PerformanceEngine` + `PatchLabDiagnostics` active |
| `T10` | Regression check on other PatchLab apps in bundle | **PASS** | YouTube Music (`16`), Obsidian (`56`), ViX (`11`), Ditu (`7`), TV Colombia Play (`3`) — `100%` untouched (`122` total patches) |
| `P-PHYS-01` | Physical battery drain (mAh/h) | **PENDING PHYSICAL DEVICE** | Cloud emulator has virtual battery |
| `P-PHYS-02` | Bluetooth A2DP/SCO hardware audio routing & device EQ HAL | **PENDING PHYSICAL DEVICE** | Cloud emulator lacks physical BT radio |
| `P-PHYS-03` | Hardware AV1/VP9 decoder & thermal performance on ARM64 SoC | **PENDING PHYSICAL DEVICE** | Limrun instance is x86_64 virtualized |
| `P-PHYS-04` | Interactive Google account OAuth sign-in via MicroG-RE | **PENDING PHYSICAL DEVICE** | Requires user credentials; GmsCore gservices provider verified responding (`MicroG-RE OK`) |

## 4. Defects Discovered & Fixed During Testing

1. **Removed legacy Views in YouTube `21.49.124` (`ClingTutorialView`, `ClingView`, `CompactYpcOfferModuleView`):**
   - Guarded with `classDefByOrNull(...) != null` so `21.46.x` remains supported while `21.49.124` applies cleanly.
2. **RxJava `BehaviorProcessor` boolean method count change (`21.49.124`):**
   - Updated `BehaviorProcessorFingerprint` in `StabilityAndStartupPatch.kt` to match `hasValue()` by its `IF_EQZ` + `INSTANCE_OF` + `INVOKE_STATIC` instruction pattern instead of assuming `count == 1`.
3. **SponsorBlock `java.io.IOException: Blocked unpatched use of SSL stack` (caught on Limrun Android 15):**
   - Routed SponsorBlock, Return YouTube Dislike, and AI Video Assistant HTTP connections through `PatchLabHttp.openConnection(URL)` (Cronet BoringSSL primary + system `SSLContext("TLS")` fallback). Verified `0` SSL errors and live SponsorBlock segment loading on re-test.
4. **APKM resource table `0x10002` overflow when pre-merged via external APKEditor:**
   - Verified direct `.apkm` patching via Morphe Desktop `v2.6.3` avoids ARSCLib `0x10002` overflow while retaining all 4 native ABI splits.
5. **RYD pill visibility inside PiP mini-window and landscape fullscreen (caught via Limrun screenshots `09`/`10`):**
   - Updated `RydEngine.java` to automatically hide the rating pill when `isInPictureInPictureMode()` or `ORIENTATION_LANDSCAPE` is active, keeping fullscreen and PiP unobstructed.
