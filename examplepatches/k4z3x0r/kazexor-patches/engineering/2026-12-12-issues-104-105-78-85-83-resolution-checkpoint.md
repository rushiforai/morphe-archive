# Engineering Checkpoint — Actionable GitHub Issues Resolution (`#104`, `#105`, `#78`, `#85`, `#83`, `#102`, `#84`) — 2026-12-12

- **Branch:** `dev` (rebased onto `origin/dev` after `v1.115.1` merge `430b8839`)
- **Test Device:** Xiaomi `22081212G` (`49d8c506`, Android 15 / API 35, `1220x2712`, `arm64-v8a`)
- **Local Test Keystore:** Dedicated out-of-repo KazeXor test key (`kazexor-local-test`, SHA-256 cert `8bb99386fa22c88b796f90b9e0d035c2af015ea62df4e1e596ba208fb01e17d0`; never committed or logged)

## 1. Root-Cause Fixes Implemented

### Zalo `#104` & `#105` — Video Call Missing Video & Camera/Video Call Crash (`SM-S918B` Android 17 / `v1.115.0`)
- **Files:** `patches/src/main/kotlin/app/zaxor/patches/zalo/EnhanceVideoCallsPatch.kt`, `extensions/zalo/src/main/java/app/zaxor/extension/zalo/call/VideoCallBeautyFilter.java`, `extensions/zalo/src/test/java/app/zaxor/extension/zalo/call/VideoCallBeautyFilterTest.java`, `patches/src/test/kotlin/app/zaxor/patches/zalo/ZaloExtensionSyncTest.kt`
- **Root Cause:**
  1. Single global static shader-state fields clobbered local and remote `org.webrtc.GlShader` instances across concurrent `EGLContext` threads, blanking video streams during calls.
  2. Rewritten beauty fragment shader broke GLSL ES 1.00 / ANGLE strict compilation (`samplerExternalOES` / `real_coord` preservation) with no live `glCompileShader` pre-check fallback.
- **Fix:**
  - Switched `VideoCallBeautyFilter` to per-`GlShader` `WeakHashMap` + `ThreadLocal` `EGLContext` state isolation (`rewriteFragmentShader(Object, String)`, `beginUseProgram(Object)`, `onUseProgram(int)`, `onReleaseShader(Object)`).
  - Preserved GLSL ES 1.00 `#extension GL_OES_EGL_image_external` / `samplerExternalOES` & `real_coord` semantics, added live GPU `glCompileShader` pre-check fallback to stock shader on compile failure, and bounded `drainGlErrors()`.
- **Verification:**
  - Unit tests (`VideoCallBeautyFilterTest`, `ZaloExtensionSyncTest`): **PASS**
  - Stock Zalo `26.12.01` (`636f5c8c4e4bfbcc7e76e2e9211e829ad999af349a1cdcd01f351af3f4ad4c1e`) -> Morphe `--validate` (`56/56` applied, `0` failed), signed APK (`f9dd7569d9be7317e1cbee2be1991a229c46022e3e630fd93e2fe991edffffba`), `dexdump -c` (`8/8` DEXes): **PASS**
  - Android 15 ART `dex2oat` verification (`art_verify_gate.py`): **PASS** (`compile='Success', hard_errors=0, 2003ms`)
  - Live cold launch + background/foreground lifecycle on `49d8c506` (`COLD 846ms`, `0` crashes): **PASS**
  - Live active 2-party Zalo video call & SM-S918B Android 17 camera flow: **REAL_DEVICE_TEST_REQUIRED** (blocked on isolated signed-out clone / reporter hardware Android 17).

### Zalo `#78` — Bubble Glass / Mini Chat Only Activates After Rotation & Gets Stuck Blurred
- **Files:** `extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/ChatBubbleGlass.java`, `extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/ChatScreenGlass.java`, `extensions/zalo/src/main/java/app/zaxor/extension/zalo/appearance/ChatTextColor.java`, `extensions/zalo/src/main/java/app/zaxor/extension/zalo/settings/ZaxorSettingsPage.java`, `extensions/zalo/src/main/java/app/zaxor/extension/zalo/ui/MessageShield.java`, `extensions/zalo/src/test/java/app/zaxor/extension/zalo/navigation/ChatScreenGlassElevationRobolectricTest.java`
- **Root Cause:** Early unattached views skipped blur/glass attachment until an orientation-change recreate; disabling the toggle left stale `GlassBubbleDrawable` / render-effect blur attached on existing rows.
- **Fix:** Added deferred `OnAttachStateChangeListener` attachment, synchronous `ChatTextColor.syncFromPrefs`, live `GlassBubbleDrawable` enabled-check, and clean row/list blur & background restore on disable.
- **Verification:** Robolectric tests (`ChatScreenGlassElevationRobolectricTest`): **PASS**; live authenticated Zalo chat bubble toggle: **REAL_DEVICE_TEST_REQUIRED**.

### Google Maps `#85` — Complete Compose M3 + GM3/Geo + XML AMOLED Black & Better Offline Maps 4-Corner Resizable Multi-Map Picker
- **Files:** `patches/src/main/kotlin/app/zaxor/patches/maps/shared/MapsPatchKernel.kt`, `patches/src/main/kotlin/app/zaxor/patches/maps/cockpit/MapsCockpitAndPrivacyPatches.kt`, `patches/src/main/kotlin/app/zaxor/patches/maps/shared/MapsConstants.kt`, `extensions/maps/src/main/java/app/zaxor/extension/maps/MapsThemeAndShapeEngine.java`, `extensions/maps/src/main/java/app/zaxor/extension/maps/MapsCommunityAlertsAndOfflineEngine.java`, `extensions/maps/src/test/java/app/zaxor/extension/maps/MapsApexOriginalEnginesTest.java`, `patches/src/test/kotlin/app/zaxor/patches/maps/MapsExtensionSyncTest.kt`
- **Root Causes:**
  1. **Half-grey `#131314` seam in Maps `26.49.00` Settings:** While XML `RecyclerView` (`android:id/list_container`) and top bar turned `#000000`, each Settings row is a Jetpack Compose `GmmComposeView` reading `#ff131314`, `#ff1e1f20`, `#ff282a2c`, `#ff333537`, `#ff1b1b1b` from Google Maps' internal 92-token GM3/Geo Compose color palette singleton (in addition to `androidx.compose.material3.ColorScheme` and Android 14+ `android.R.color.system_*_dark`).
  2. **Better Offline Maps picker:** Stock `OfflineMapsParameters` gates the built-in 4-corner-handle resizable multi-map offline picker (`"1 map"`, draggable corners) behind a boolean feature flag read alongside `maxAreaKm2` (`117,649 km²`).
- **Fixes:**
  1. Clean-room structural `hookComposeDarkColorScheme()` (Material 3 `ColorScheme.<init>`) + `hookGmmGeoComposeColorPalette()` (discovers dark & sibling light GM3/Geo Compose palette tables structurally with zero hardcoded R8 names, cross-checks dark-in-Dark / non-dark-in-Light to exclude text tokens, and wraps every `iget-wide` read of dark surface fields through live-toggleable `remapComposeSurfacePureBlack` / `Container` / `ContainerHigh`), plus `Resources`/`Context`/`TypedArray` `getColor*`/`getColorStateList*` and `Dialog.show()` hooks, `26.49.00` XML dark surface tokens (`gmm_night_white`, `settingslib_materialColorSurfaceContainer*`, `android.R.color.system_*_dark`), and R8-safe `MaterialShapeDrawable`/`CardView` remapping.
  2. Clean-room structural `ensureMapsOfflineLimitsUnlocked()` hooking BOTH every `iget-wide` of `maxAreaKm2` (`overrideMaxOfflineAreaKm2(J)J` -> `1,500,000 km²`, ~12.7× stock) AND the companion static boolean feature-flag helper (`overrideResizableOfflinePicker(Z)Z` -> `true` when `BETTER_OFFLINE_MAPS` is enabled).
- **Verification:**
  - Unit & sync tests (`MapsApexOriginalEnginesTest`, `MapsExtensionSyncTest`): **PASS**
  - Stock Maps `26.49.00.1032234246` (`ed1f2139c276eda09d1c300f88d9a8047edaec8ac5e8666bd39cd55decc61f80`) -> Morphe `--validate` (`45/45` applied, `0` failed), signed v4 APK (`f730731f8f6bcfd3c34f2510156c52f044ca973f1b2025dc8bd430d5ffca8367`, `92,507,862` bytes), `dexdump -c` (`14/14` DEXes `0` failures): **PASS**
  - Verified DEX hook sites: `remapComposeSurfacePureBlack=88`, `remapComposeSurfaceContainer=146`, `remapComposeSurfaceContainerHigh=68`, `overrideMaxOfflineAreaKm2=7`, `overrideResizableOfflinePicker=3`, `interceptTypedArrayGetColor=104`, `interceptTypedArrayGetColorStateList=16`, `interceptGetColorStateList=7`, `interceptDialogShow=47`, `registerCronetStreamBuilder=15`, `observeGrpcStatusDescription=232`.
  - Android 15 ART `dex2oat` verification (`art_verify_gate.py`): **PASS** (`compile='Success', hard_errors=0, 2359ms`)
  - Live Android 15 visual/UI verification: Account Menu `95.57% #000000` (`0.06%` stock charcoal), Offline Maps home `92.82% #000000` (`0.12%` stock charcoal), v4 cold launch + Settings `GmmComposeView` launch (`0` crashes): **PASS**; final signed-in 4-corner offline picker & Settings row-color screenshot on reporter's non-root device: **REAL_DEVICE_TEST_REQUIRED** (honestly noted per Rule 16).

### Locket `#83` — Missing Video Recording & Custom Widget Frames on React Native `1.247.3`
- **Files:** `patches/src/main/kotlin/app/zaxor/patches/locket/gold/UnlockLocketGoldPatch.kt`, `extensions/locket/src/main/java/app/zaxor/extension/locket/LocketPatchFeature.java`, `extensions/locket/src/main/java/app/zaxor/extension/locket/LocketNative223ConfigBridge.java`, `extensions/locket/src/main/java/app/zaxor/extension/locket/LocketRemoteConfigStore.java`, `extensions/locket/src/test/java/app/zaxor/extension/locket/LocketNative223RegressionTest.java`
- **Fix:** Completed dual-architecture `Unlock Locket Gold` for React Native `1.247.3` (Hermes `android_gold_subscription_override` + `GoldSubscriptionWatcher` + `LocketRemoteConfigStore` merging Gold `feature_gates`: `video`, `longer_video`, `custom_widget_frames`, `app_icon_picker`, `camera_theme`) alongside Native `2.2.3`.
- **Verification:**
  - Unit tests (`LocketNative223RegressionTest`): **PASS**
  - Stock Locket `1.247.3` (`1fdd4693e0969dd01e58db2f6af3a63f708382a534de7a20f3d6f1f2158000ed`) -> Morphe `--validate` (`63/63` applied, `0` failed), signed APK (`bdb08dbd71ac95d5176afe0bddbf077222d336c6cf3c7243d5dc4a38fac9544d`), `dexdump -c` (`7/7` DEXes `0` failures), Hermes HBC v96 (`10,756,024` bytes) contains `android_gold_subscription_override`: **PASS**
  - Live device test of `1.247.3`: **BLOCKED** (personal `com.locket.Locket` `2.2.3` on test device preserved untouched per safety rules; reporter confirmation requested).

### Google Maps `#84` & Zalo `#102` + Concurrent Workspace Improvements
- **Maps `#84`:** Auto-healing MicroG-RE `v7.5.0` OAuth project-mismatch fallback (`MapsApiIdentityBridge` Cronet/gRPC bridge) + `RestartDetectionBroadcastReceiver` clone disablement + Maps X0R 10 live UX/edge-to-edge/Predictive-Back fixes (see `engineering/2026-12-12-maps-x0r-all-features-device-verified-checkpoint.md`).
- **Zalo `#102`:** Already fixed in `4a0502e3` (`v1.115.1`), plus Zalo Call Recording Library UI upgrade (`RecordingLibrary.java`, `CallBubbleDrawables.java`, `CallWaveformView.java`, Robolectric & index tests).

## 2. Issue Triage Governance (Rules 30, 31, 34)
- Actionable issues updated with factual commit/release evidence (kept **OPEN** pending reporter confirmation per Rule 31): `#104`, `#105`, `#78`, `#85`, `#83`, `#102`, `#84`.
- Untouched open issues: `#82` (awaiting `Stevi0us` confirmation), `#90` (automated Downstream Watch tracker, Rule 34).
