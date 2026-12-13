# Engineering Checkpoint — Community Feedback Digest Audit & Remaining Fixes (`2026-12-13`)

- **Date (UTC):** 2026-12-13
- **Branch:** `dev`
- **Source Digest:** 31 Gmail threads (09–12/12/2026 GMT+7) covering Google Maps, Zalo, Spotify, Google Photos, Locket, removed apps (Instagram, TikTok, CapCut, SoundCloud), and Morphe governance.
- **Test Device:** Xiaomi 12T Pro (`22081212G`, Android 15 / API 35, `arm64-v8a`, rooted KernelSU; serial omitted). Stock apps untouched; isolated clones only (`com.google.android.apps.maps.x0r`, `com.zing.zalo.clone`, `com.spotify.music.x0r`).

## 1. Ticket-by-Ticket Audit Ledger (Already Fixed vs. Fixed Now vs. Out-of-Scope)

| Ticket | App / Version | Verdict | Verified Evidence |
| :--- | :--- | :--- | :--- |
| `MAP-01` | Maps `26.49` (`v1.116.0`) | **ALREADY FIXED** (`v1.118.0`/`v1.119.0`) | `MapsDynamiteCertificatesFix` (`#112`, `#118`) prevents `Missing DynamiteApplicationContext` startup crash on Clone & non-Clone installs. |
| `MAP-02` | Maps `26.49` (`v1.115.1`) | **FIXED & UPGRADED TODAY** | Full-width `+/-` divider bug fixed in `v1.115.2`; upgraded today with draggable right-edge vertical grip (`KEY_ZOOM_CLUSTER_Y_PCT`) so users on any screen ratio can move `+/-` out of the center cleanly. |
| `MAP-03/04/05/07` | Maps `26.49` (`v1.80`–`v1.108`) | **ALREADY FIXED** (`v1.115`–`v1.119`) | Auto-healing MicroG-RE OAuth fallback (`MapsApiIdentityBridge`), Smart GMS Location Router (`#84`), and Dynamite guard (`#112`/`#118`). |
| `MAP-06` | Maps `26.49` (`v1.82.1`) | **OBSOLETE / REPLACED** | Legacy pre-`v1.96.0` Maps bundle deleted; clean-room Maps X0R has zero `bfmd` reflection, clean `zaxor_automotive_app_desc.xml`, and optional `androidAutoTemplateOnly` option (`REAL_DEVICE_TEST_REQUIRED` on Android Auto head unit). |
| `FR-MAP-01` | Maps `26.49` (`v1.106.1`) | **IMPLEMENTED TODAY** | Added Waze-style 1-tap local Road Hazard Reporter (`POLICE`/`SPEED_CAMERA`/`ACCIDENT`/`TRAFFIC_JAM`/`ROAD_HAZARD`/`ROAD_CLOSED` + GeoJSON export) & itemized `Route Toll Sections Breakdown` (`D1`, `CT.01`, `A1`, `Mýtné`, `Thu phí`, `Toll`) in `MapsCommunityAlertsAndOfflineEngine.java` + `MapsX0RSettingsActivity.java`. |
| `FR-MAP-02` | Maps `26.49` (`v1.115.1`) | **IMPLEMENTED TODAY** | Added Speed-Adaptive Auto-Zoom & 3D Tilt (`evaluateSpeedAutoZoom`, `performSyntheticTilt`, 50 km/h city zoom+3D tilt vs >=80 km/h highway zoom-out, 12s cooldown + hysteresis) in `MapsViewDeclutterAndZoomEngine.java` + `MapsLiveHud.java` + `MapsX0RSettingsActivity.java`. |
| `ZALO-01` | Zalo `26.12.01` (`v1.117.0`) | **ALREADY FIXED** (`v1.118.0`/`v1.119.0`) | `MessagesView.J7`/`E7` synchronous `resolveMessagesListPaddingTop` (`#115-B/C`) eliminates header/text overlap on Full-Bleed & `Ưu tiên | Khác`. |
| `ZALO-02/03` | Zalo `26.12.01` (`v1.104.0`) | **ALREADY FIXED** (`v1.115+`) | Clean-room `RecalledMessageVaultPatch.kt` (`FEATURE3_RECALLED_MESSAGE_VAULT`) and `ReactionControlsPatch.kt` (`FEATURE2_REACTION_CONTROLS`) are both present and bundled in Recommended. |
| `ZALO-04` | Zalo `26.12.01` (`v1.101.1`) | **ALREADY FIXED** | `RecordingProgressUi.shouldShowFallbackToast` suppresses post-recording toasts by default when progress popup is disabled (while preserving active in-call privacy indicators). |
| `ZALO-05` / `FR-ZALO-02` | Zalo `26.12.01` (`v1.86.0`) | **FIXED TODAY (P1 Accessibility)** | Added `VoiceModeAccessibility.java` (hooked via `ZaloEnv` & `ChatScreenGlass`): applies bilingual TalkBack `contentDescription`, `IMPORTANT_FOR_ACCESSIBILITY_YES`, `Button` role delegate, and `>= 48dp` `TouchDelegate` hit expansion on Zalo's tiny voice-to-text / voice-message mode switch without changing visuals. |
| `FR-ZALO-01` | Zalo `26.12.01` (`v1.106.1`) | **ALREADY IMPLEMENTED** (`v1.115.2`/`v1.116.0`) | `RecordingLibrary` + `CallRecordingIndex` + `CallWaveformView` chat-timeline call recording library by contact with direction/date grouping, waveform scrubber & share. |
| `SPOT-01/02/03` | Spotify (`v1.74`–`v1.82.1`) | **REPLACED CLEAN-ROOM TODAY** | Legacy Spotify deleted in `v1.96.0`; replaced today by the 40-patch 100% clean-room Spotify X0R Suite for `9.2.8.2987` (0% entitlement/DRM spoofing). |
| `PHOTOS-01` | Photos `8.3.0` (`v1.97.0-dev.2`) | **ALREADY FIXED** (`v1.119.0` `#120`) | `photosGmsCoreSupportPatch` set to `default = true`, Clone depends on it, full MicroG-RE `7.6.1` routes + Dynamite crash guard. |
| `FR-LOCKET-01` | Locket `1.247.3` (`v1.102.0`) | **ALREADY IMPLEMENTED** | `Gallery Still-Photo Upload & Flash Swap` already exists in `LocketFlagshipSuites.kt`. |
| `IG-01/02`, `FR-IG-01`, `TT-01/02`, `FR-TT-01`, `CAP-01`, `FR-SC-01` | Removed Apps (`v1.80`–`v1.82.1`) | **OUT OF PORTFOLIO (REMOVED IN `v1.96.0`)** | Permanently removed per Morphe governance (`docs/PROVENANCE.md` Section 5). |
| `FR-MSG-01` | Messenger (`v1.69.0`) | **DEFERRED / WIP** | Covert call recording prohibited; Messenger WIP is separate from this audit. |
| Section I | Morphe Governance | **COMPLIANT** | `README.md` concise & accurate (no 52-channel claim), `PROVENANCE.md` up to date, `provenance_attribution_gate.py --strict` PASS (`0` errors, `0` warnings). |

## 2. Verification Ledger (Real Runs)

| Check | Status | Details |
| :--- | :--- | :--- |
| `VoiceModeAccessibilityTest` (`:extensions:zalo:testDebugUnitTest`) | **PASS** | `3/3` PASS (`0 failures`, `0 skips`) |
| `MapsFeedbackFixesTest` (`:extensions:maps:testDebugUnitTest`) | **PASS** | `3/3` PASS (`0 failures`, `0 skips`) |
| Full Maps & Zalo Extension + Patch Regressions | **PASS** | `:extensions:maps:testDebugUnitTest`, `:extensions:zalo:testDebugUnitTest`, `:patches:test` (Maps + Zalo filters) exit `0` |
| `AnimalSniffer` API 26 (`:patches:checkAndroidApi`) | **PASS** | Clean after R8 `maps.mpe` & `zalo.mpe` builds |
| CI Strict Gates (`provenance --strict`, `bytecode_safety --strict`, `portfolio_quality`) | **PASS** | `errors=0`, `warnings=0`, `HIGH=0`, `blockers=0` |
| Maps X0R Clone (`com.google.android.apps.maps.x0r`, 44 patches) on Android 15 | **PASS** | Patched `14.0s`, `apksigner v3=true`, SHA-256 `967C828AE751A232189A6BF58778F072B4BE5172EB83584E0F1621947099B531`, cold launch + `zaxor-maps://settings` `0 FATAL` *(road driving & Android Auto head unit: `REAL_DEVICE_TEST_REQUIRED`)* |
| Zalo X0R Clone (`com.zing.zalo.clone`, 56 patches) on Android 15 | **PASS** | Patched `50.3s`, `apksigner v3=true`, SHA-256 `0060B8A56B1BE854C7087CED005ED463FAA58218DE5243BCBC1616A8E7D48AF4`, cold launch `0 FATAL` *(live TalkBack screen-reader check in authenticated chat: `MANUAL_TEST_REQUIRED`)* |
