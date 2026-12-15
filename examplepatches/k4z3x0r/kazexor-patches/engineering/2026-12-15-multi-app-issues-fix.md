# Engineering Checkpoint — Multi-App GitHub Issue Resolution (`dev`)

- **Date:** 2026-12-15
- **Branch:** `dev`
- **Scope:** Full triage of all 29 open GitHub issues on `k4z3x0r/kazexor-patches`, code fixes across 6 apps (`Maps`, `Locket`, `Zalo`, `Messenger`, `Photos`, `Instagram`), CI verification, and evidence-backed issue updates/closures.

## Issues Resolved & Fixed

1. **#210 (`app:maps`, `bug`) — Crash on Share & Location Sharing Avatar Tap**
   - `extensions/maps/src/main/java/app/zaxor/extension/maps/MapsX0RRuntime.java`: Expanded background GMS `SecurityException` containment (`Calling uid`, `does not belong to`, `locationsharing`, `people.service`) and wrapped `interceptSharedText` / `interceptIntentPutExtraCharSequence` in defensive `try/catch` guards.
   - `patches/src/main/kotlin/app/zaxor/patches/maps/shared/MapsPatchKernel.kt`: Added `getUriForFile`, `grantUriPermission`, `createChooser`, and `getIdentifier` to `UNSAFE_PKG_SPOOF_CALLEES` so `FileProvider` / Share URIs never receive a spoofed package name on cloned builds.

2. **#208 (`app:locket`, `bug`) — Black Screen / Instant Exit on Android 17 (Redmi K80 Ultra, Locket 2.2.3)**
   - `extensions/locket/src/main/java/app/zaxor/extension/locket/LocketPatchesSettings.java`: Installed a cold-start `AuroraCrashFlightRecorder` `UncaughtExceptionHandler` persisting PII-redacted `locket-last-crash.txt`, and isolated every startup initializer in `init(Context)` with `try/catch (Throwable)` guards.
   - `extensions/locket/src/main/java/app/zaxor/extension/locket/LocketPatchesEntry.java`: Isolated every step in `install(Activity)` and its 450ms `postDelayed` preview callback with `try/catch (Throwable)` guards so neither `MainActivity` nor `LocketPatchesDialog` can crash on Android 17 / HyperOS.

3. **#204 (`app:zalo`, `bug`) — Chatlist Long-Press Popover Card Missing Background (Samsung OneUI 8.0 / Android 16 / AMOLED)**
   - `extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/ConversationGlass.java`: Set elevated frosted card backdrop base color (`0xFF1C2230` dark / `0xFFF4F7FC` light), explicit high-contrast glass tints (`setTints`), and `setLensHairline(true)` **after** `LiquidGlassNav.styleOverlay(glass)` so `PrismOpticsRenderer` (API 33+) never paints opaque `#000000` over the card surface.

4. **#169 (`app:messenger`, `bug`) — Edited Message Original Text & Story Auto-Advance Freeze**
   - `extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerRecalledMessageKeeper.java` & `MessengerRecalledVaultStore.java` & `MessengerWave6Test.java`: Rejected sentinel `offlineId` (`"0"`, `"-1"`, `"null"`), enforced strict message identity matching, and normalized whitespace/zero-width chars before flagging `[Đã sửa · Gốc: ...]`.
   - `extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerWave7Helpers.java`: Broadened `isAutoAdvanceTrigger` to also catch `TIMEOUT` and `*_END` while keeping manual taps/swipes/replies untouched.

5. **#209 (`app:messenger`, `enhancement`) — Call Screen Video + Two-Way Audio Recorder (`.mp4`)**
   - `extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerCallVideoRecorder.java`: New clean-room 100% Non-Root API 26+ `PixelCopy` + H.264 `MediaCodec` + AAC `MediaCodec` + `MediaMuxer` recorder saving `.mp4` to `Movies/MessengerAurora/` with graceful `.wav` fallback.
   - Wired into `MessengerSettings.java` (`KEY_CALL_REC_VIDEO`), `MessengerSettingsDialog.java`, and `MessengerSystemAndCallsHelpers.java`.

6. **#174 (`app:photos`, `bug`) — Day / Week / Month Timeline Zoom Layout Not Visible**
   - `extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosHooks.java` & `patches/src/main/kotlin/app/zaxor/patches/photos/feed/PhotosCleanAndAiPatches.kt`: Added `wrapTimelineFaceUiSupplier(BooleanSupplier stock)` so disabling the optional `LAB_TIMELINE_FACE_UI_SUPPLIER` override preserves Google Photos' original stock `BooleanSupplier` instead of forcing `debug.photos.enable_adaptive_initial_timeline_zoom` to `false`.

7. **#205 (`app:instagram`, `enhancement`) — Material 3 Dynamic Accent & Liquid Glass Chrome**
   - `extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramFeedAndUiApexEngine.java`: Upgraded `applySurfaceTheme(Activity)` with a live throttled `OnGlobalLayoutListener`, Android 12+ Material You `system_accent1_200` dynamic color extraction, frosted rounded glass styling for `tab_bar` / `action_bar` / `row_thread_composer`, and selected tab accent tinting (compatible with both True Black OLED and Dark Gray modes).

## Issues Closed with Verified Evidence
- **#207 (`app:zalo`):** Reporter `@tiencanh1102` confirmed resolved.
- **#146 (`app:locket`):** Reporter confirmed iOS App Store `2.77.1` on iPhone 15 (Android-only project).

## Verification Results
- `:extensions:maps:test` — **PASS**
- `:extensions:locket:test` — **PASS**
- `:extensions:zalo:test` — **PASS**
- `:extensions:messenger:test` — **PASS**
- `:extensions:instagram:test` — **PASS**
- `:extensions:photos:test` — **PASS**
- `:patches:compileKotlin` — **PASS**
- `scripts/provenance_attribution_gate.py --strict` — **PASS** (`sources=1439 modified_by=0 patches=1216 errors=0 warnings=0`)
- `scripts/bytecode_safety_gate.py` — **PASS**
- `scripts/verify_return_hooks_audit.py` — **PASS**
- `scripts/portfolio_quality_gate.py` — **PASS** (`blockers=0 warnings=0`)
- Real-device verification: **NOT_RUN** (no ADB device attached in this session).
