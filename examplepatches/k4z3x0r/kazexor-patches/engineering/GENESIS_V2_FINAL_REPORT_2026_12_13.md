# KAZEXOR GENESIS V2 — Final Research & Engineering Report (2026-12-13)

- **Repository:** `https://github.com/k4z3x0r/kazexor-patches` (`dev`, latest Pre-release `v1.137.0-dev.7`, **524** unique modular patches)
- **Physical Rooted Device:** Xiaomi `22081212G` (`49d8c506`), Android 15 (API 35), `arm64-v8a`, `1220x2712 @ 480dpi`, KernelSU `uid=0(root)`

## 1. Provenance & Architecture Classification (Section 7)
- **Category A (Independently Authored Original KazeXor Implementations):**
  - `StructuralFlagHookEngine` v2, `AuroraFlagLabStore`, `AuroraExclusiveSettingsEntry`, `AuroraGraphics.isGpuBlurOperational()` (8×8 `HardwareRenderer` + `RenderNode` + `RenderEffect` probe).
  - `SpotifyHiddenLabPatches.kt` (4 patches, 18 RemoteConfig flags) & `SpotifySettingsMenuPatch.kt` (`SpotifySettingsActivity` direct exported deep-link fix).
  - `InstagramPowerWave2Patches.kt` (5 patches) + `TigonRequestBuilder.<init>(String, String)` network filter + `ClipboardManager` auto-sanitizer.
  - `LocketConstants.kt` (`AppTarget minSdk = 29` alignment).
- **Category D (Legitimately Reused Frameworks):** Morphe Patcher 2.7, Android SDK API 26–37, Kotlin, Gradle, JUnit 4/5.
- **Category E (Unjustified / Unknown Provenance):** `0` (`provenance_attribution_gate.py --strict`: `PASS`, `sources=1237`, `errors=0`, `warnings=0`).

## 2. All-8-App Verification Matrix
| App | Target Version | Patches | Morphe / Build | Real-Device (`49d8c506`) Status |
| :--- | :--- | :---: | :--- | :--- |
| **Spotify** | `9.2.8.2987` | 47 | `PASS` (`45/45` applied, `8.4s`) | `PASS` — `SpotifySettingsActivity` Hub (`11/43`), `ERRORS=NONE` |
| **Instagram** | `458.0.0.58.163` | 42 | `PASS` (`41/41` applied, `6.6s`) | `PASS` — `InstagramSettingsActivity` Hub (`8/41`) + Toggle/Restart persistence |
| **Messenger** | `590.0.0.61.199` | 151 | `PASS` (`147/147` applied) | `PASS` — `MessengerSettingsActivity` Hub (`84/149 -> 0/149 -> restored`), `ERRORS=NONE` |
| **Google Maps** | `26.49.00.1032234246` | 49 | `PASS` (`45/45` applied) | `PASS` — `MapsX0RSettingsActivity` Hub (`13/58`), `ERRORS=NONE` |
| **Google Photos** | `8.4.0.1038368332` | 37 | `PASS` (`34/34` applied) | `PASS` — `PhotosSettingsActivity` Hub (`24/41`), `ERRORS=NONE` |
| **Zalo** | `26.12.01` | 61 | `PASS` (`56/56` applied) | `PASS` — Cold-start `com.zing.zalo.zaxor.icon.Original`, `ERRORS=NONE` (`uiautomator` blocked by `FLAG_SECURE`/animation; deep UI `MANUAL_TEST_REQUIRED`) |
| **Netflix** | `9.95.0 build 3 74836` | 72 | `PASS` (`--validate` `14.4s`) | `REAL_DEVICE_TEST_REQUIRED` (stock-only on device per Rule 15) |
| **Locket Widget** | `2.2.3` | 65 | `PASS` (`--validate` `4.3s`, `0 ERROR` after `minSdk=29`) | `REAL_DEVICE_TEST_REQUIRED` (stock-only on device per Rule 15) |

## 3. GitHub Issues & Release Workflow Status
- **Latest Dev Release:** `v1.137.0-dev.7` (`Pre-release`, `2026-12-13T14:34:06Z`), `CI` & `CodeQL` passing on `dev`.
- **Issues Triaged:** `#153` (fixed in `LocketPatchesSettings.java` + `LocketPatchesDialog.java`), `#169` (API 31 GPU blur already probed via `AuroraGraphics.isGpuBlurOperational()`; edited-message original badge requires `RECALLED_MESSAGE_VAULT` + `isRecalledEditHistoryEnabled()` active prior to edit).
- **24–48h Stable Promotion Rule:** Respecting `AGENTS.md` Rule 27; `dev -> main` PR remains open for the validation window.
