# Engineering Checkpoint — Multi-App GitHub Issues Wave 2 (`dev`)

- **Date:** 2026-12-15
- **Branch:** `dev`
- **Scope:** Verified root-cause fixes & clean-room features across 5 apps (`Locket`, `Maps`, `Spotify`, `Messenger`, `Zalo`) resolving active community bugs and feature requests (`#208`, `#219`, `#170`, `#210`, `#199`, `#169`, `#218`, `#204`, `#217`, `#220`).

## Fixes & Features Implemented

1. **#208 (`app:locket`, `bug`) — Cold-Start `StackOverflowError` Crash (`locket-last-crash.txt`)**
   - **Root Cause:** Mutual infinite recursion between `LocketVersionSpoof.getVersionCode` and Morphe's built-in `app.morphe.extension.all.versioncode.DisablePlayStoreUpdatesPatch.getVersionCode` when both Play Store update shields were selected.
   - **Fix:**
     - `patches/src/main/kotlin/app/zaxor/patches/locket/updates/DisablePlayStoreUpdatesPatch.kt`: Excluded `Lapp/zaxor/extension/`, `Lapp/morphe/extension/`, and `Lapp/revanced/extension/` from `PackageInfo.versionCode` / `getLongVersionCode()` rewrites.
     - `extensions/locket/src/main/java/app/zaxor/extension/locket/LocketVersionSpoof.java`: Added a `ThreadLocal<Boolean> IN_CALL` re-entrancy guard to both `getVersionCode` and `getVersionCodeLong`.

2. **#219 (`app:locket`, `bug`) — Photo Upload Blocked on Send & Unintended Color/Filter Cast on Locket 2.4.1**
   - **Root Cause:**
     - `LocketWave14ApexEngine.getKelvinPreset()` defaulted to `4600K` (warm amber cast) instead of neutral `5500K`.
     - `LocketPhotoProcessor.createNative241CapturedBitmap` did not record `lastNative241CompressGradedMs`, allowing `gradeLatestNative241DraftImage` and `compressNative241CapturedPhoto` to re-grade the same capture 2x–3x.
     - `LocketNative223ConfigBridge` hardcoded `android_upload_thumbnail_image_size = "2160"` and forced `android_upload_use_webp_thumbnail = "false"` (pure JPEG) whenever `HIGH_QUALITY_MEDIA` was active, pushing uploads over Locket's storage payload ceiling.
   - **Fix:**
     - `extensions/locket/src/main/java/app/zaxor/extension/locket/LocketWave14ApexEngine.java`: Defaulted `KEY_KELVIN` to `5500K` (identity no-op) and skipped color-matrix allocation when `kelvin == 5500`.
     - `extensions/locket/src/main/java/app/zaxor/extension/locket/LocketPhotoProcessor.java`: Added 5s single-pass grading deduplication across `createNative241CapturedBitmap`, `gradeLatestNative241DraftImage`, and `compressNative241CapturedPhoto`.
     - `extensions/locket/src/main/java/app/zaxor/extension/locket/LocketNative223ConfigBridge.java`: Gated `android_upload_use_webp_thumbnail` strictly on `FORCE_JPEG_UPLOADS` and dynamically respected `HQ_IMAGE_SIZE_PX` / `HQ_IMAGE_QUALITY_PCT` with safe JPEG payload caps (`<= 1920px`, `<= 0.92`).

3. **#210 (`app:maps`, `bug`) — Clone Build `NullPointerException` on Share (`maps-last-crash.txt`)**
   - **Root Cause:** Verified via REA JADX inspection of stock `apks/maps/base.apk`: Maps initializes a static `ImmutableMap<String, Integer>` in `<clinit>` mapping `"com.google.android.apps.gmm.*"`, `"com.google.android.apps.maps"` to app-type IDs and looks up `Application.getPackageName()` with `Objects.requireNonNull()`, throwing `NullPointerException` on cloned packages (`com.google.android.apps.maps.x0r`).
   - **Fix:** `patches/src/main/kotlin/app/zaxor/patches/maps/system/MapsSystemAndCoexistPatches.kt`: Added a zero-obfuscation structural `<clinit>` string rewrite replacing `"com.google.android.apps.maps"` with `newPkg` inside the package-variant map initializer.

4. **#199 (`app:spotify`, `bug`) — Restart Button & Remote Config Lab Crash**
   - **Root Cause:** `SpotifyRuntime.restartApp` scheduled `Process.killProcess` 150ms *after* `startActivity` + `finishAffinity`, killing the newly relaunched Activity on Android 14–17; `SpotifySettingsDialog` launched Spotify's stripped debug-only `RemoteConfigurationDebugActivity`.
   - **Fix:**
     - `extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifyRuntime.java`: Switched to synchronous `AuroraMotion.killProcessCleanly()` immediately after `startActivity(makeRestartActivityTask(...))`.
     - `extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifySettingsDialog.java`: Wired the button to our crash-free clean-room `SpotifyRemoteConfigLab.open(host, isVi())`.

5. **#169 & #218 (`app:messenger`, `bug` + `enhancement`) — Story Auto-Advance Freeze & 1-Tap Story Anonymous Eye Toggle**
   - **#169 Fix:** `patches/src/main/kotlin/app/zaxor/patches/messenger/media/X0rStoryFreezeEndPatch.kt` + `MessengerWave7Helpers.java`: Structurally hooked `MontageProgressIndicatorView`'s `AnimatorListenerAdapter.onAnimationEnd(Animator)` (zero hardcoded obfuscated names) so Stories genuinely freeze at 100% instead of advancing to the next card/person while preserving manual taps and swipes.
   - **#218 Feature:** `extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerStoryQualityDownloader.java`: Added a clean-room 1-tap `StoryEyeToggleView` button (slashed emerald eye = Anonymous ON, open slate eye = Normal OFF) right on the Messenger Story viewer screen, strictly gated by `MessengerSettings.isApplied(ANONYMOUS_STORIES)`.

6. **#204 & #217 (`app:zalo`, `bug` + `enhancement`) — Popover Card Border Artifacts & Dynamic Island / Magic Capsule Notifications**
   - **#204 Fix:** `extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/ConversationGlass.java`: Disabled cross-window prism edge refraction (`setBlurOnly(true)`, `setLensHairline(false)`) and removed duplicate foreground rim drawables on `PopupWindow` cards so borders render cleanly on Samsung OneUI 8.0 / AMOLED black.
   - **#217 Feature:** `extensions/zalo/src/main/java/app/zaxor/extension/zalo/messages/ZaloDynamicIsland.java` + `NotificationPrivacyShield.java` + `ZaxorSettingsPage.java`: Added opt-in (default OFF) Dynamic Island / Magic Capsule notification support (Android 16+ `android.requestPromotedOngoing` / `android.shortCriticalText` + concise `tickerText` + frosted in-app Obsidian Dynamic Island capsule pill with outlined API 28+ `Api28Cutout`).

## Verification Results
- `:extensions:locket:test` — **PASS**
- `:extensions:maps:test` — **PASS**
- `:extensions:spotify:test` — **PASS**
- `:extensions:messenger:test` — **PASS**
- `:extensions:zalo:test` — **PASS**
- `:patches:compileKotlin` — **PASS**
- `scripts/bytecode_safety_gate.py` — **PASS**
- `scripts/verify_return_hooks_audit.py` — **PASS**
- `scripts/portfolio_quality_gate.py` — **PASS** (`blockers=0 warnings=0`)
- Real-device verification: **NOT_RUN** (no ADB device attached in this session).

## Follow-Up Fixes (`#222`, `#176`)

7. **#222 (`app:zalo`, `bug`) — Dynamic Island Cutout Alignment, Stuck Call Pill & Honor Magic Capsule Recognition**
   - `patches/src/main/kotlin/app/zaxor/patches/zalo/NotificationPrivacyShieldPatch.kt`: Declared `<uses-permission android:name="android.permission.POST_PROMOTED_NOTIFICATIONS"/>` in `AndroidManifest.xml` so Android 16/17 Live Updates & Honor MagicOS Magic Capsule recognize Zalo in system settings outside the app.
   - `extensions/zalo/src/main/java/app/zaxor/extension/zalo/messages/ZaloDynamicIsland.java` & `ZaloEnv.java`: Docked the in-app capsule flush with `DisplayCutout.getBoundingRects()` top edge, tracked `WeakReference<View> activePillRef` + per-view self-dismiss + `onActivityPaused` cleanup + call-ended text detection so call capsules never stick on screen after hanging up, and wired `ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS` prompt on API 36+.

8. **#176 (`app:spotify`, `bug`) — Play Store Installer & VersionedPackage Trust Hardening (Android 15)**
   - `patches/src/main/kotlin/app/zaxor/patches/spotify/setup/SpoofSpotifySignaturePatch.kt` & `SpotifySignatureTrust.java`: Extended signature trust to cover `PackageManager.getPackageInfo(VersionedPackage, ...)`, `getInstallerPackageName`, and Android 11+ `getInstallSourceInfo()` (`getInstallingPackageName` / `getInitiatingPackageName` -> `"com.android.vending"`).

9. **#78 (`app:zalo`, `bug`) — Open Mini Chat (`HostFrameLayout`) Stuck Semi-Transparent After Screen Rotation**
   - `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ChatHeadAction.java`: In `reconcileOverlayWindows`, ensured touchable open `HostFrameLayout` windows (`!notTouchable[i] && MiniChatRestMode.isHost(view)`) always restore `requestedAlpha = 1.0f` instead of remaining trapped at a capped passthrough alpha (`~0.75f`) after screen rotation or window flag transitions.

10. **#225 (`app:zalo`, question) & #174 (`app:photos`)**
    - `#225`: Verified from user screenshots (`MapLibre © OpenFreeMap / OpenMapTiles / OSM`) that repeated static map preview coordinates come from MicroG's MapLibre Lite-Mode renderer, not KazeXor Patches; explained and closed.
    - `#174`: Confirmed commit `d978b79d` is included in `v1.149.0` (and `v1.148.0`).


