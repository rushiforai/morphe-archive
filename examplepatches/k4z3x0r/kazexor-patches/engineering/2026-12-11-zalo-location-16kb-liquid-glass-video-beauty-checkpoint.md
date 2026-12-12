# Engineering Checkpoint — Zalo 16KB MicroG Maps Crash Fix, Full-Bleed Liquid Glass & Video Call Beauty Studio

- **Date:** 2026-12-11
- **Target App:** Zalo (`com.zing.zalo`, `26.12.01`)
- **Branch:** `dev`
- **Provenance:** 100% clean-room KazeXor Patches engineering (zero third-party code copied)

## 1. Root Causes & Delivered Changes

### A. P0 Crash Fix: Zalo Location (`Vị trí`) Crash on 16KB Page-Size Devices (`Android 15/16/17`)
- **Evidence:** User bug log `zaxor-log-20261211-211129.txt` (OPPO CPH2873, Android 17 / API 37) recorded 4 consecutive fatal crashes on `main` when opening `ShareLocationWithMapView -> MapZaloView`:
  `java.lang.UnsatisfiedLinkError: No implementation found for void com.mapbox.mapboxsdk.net.NativeConnectivityListener.initialize()`.
- **Binary Inspection:** `microg-re/base.apk` bundles `lib/arm64-v8a/libmapbox-gl.so` with ELF64 `PT_LOAD p_align = 4096 (0x1000)` across all 3 LOAD segments. On 16KB page-size devices, `System.loadLibrary("mapbox-gl")` fails, `com.mapbox.mapboxsdk.LibraryLoader.load()` swallows the error leaving `loaded == false`, and the subsequent JNI call crashes Zalo.
- **Fix (`MapsMicroG.java`, `GoogleMapsMicroGPatch.kt`, `ZaxorSettingsPage.java`):**
  - Added pure-Java ELF32/ELF64 `PT_LOAD` `p_align` validator (`parseMinElfLoadAlignment`, `isElfAlignmentCompatibleWithPageSize`, `resolveRuntimePageSize` via `Os.sysconf(_SC_PAGESIZE)`).
  - Scans MicroG's native library directory and APK ZIP entries for `libmapbox-gl.so` / `libmaplibre.so`, plus executes an active reflective `LibraryLoader.load()` + `loaded` boolean preflight probe (`verifyNativeMapsBackendReady`).
  - Rejects incompatible 4KB MicroG Mapbox packages cleanly before returning MicroG Dynamite context, falling back seamlessly to stock Google Play Services with zero crash and full diagnostic logging.
  - Added live toggle (`ZaxorPrefs.GOOGLE_MAPS_VIA_MICROG`, default `true`) in X0R Settings (`Backup & Maps`) gated by `FEATURE3_GOOGLE_MAPS_MICROG`.

### B. Opt-In Full-Bleed iOS 26 Floating Liquid Glass Mode
- **Design:** Strictly opt-in (`ZaxorPrefs.LIQUID_GLASS_FULL_BLEED`, default `false`) under X0R Settings (`Navigation -> Liquid glass navigation bar`), preserving standard layout for users who prefer the stock bar placement.
- **Implementation (`LiquidGlassNavigationBarPatch.kt`, `LiquidGlassNav.java`, `PrismOpticsRenderer.java`, `LiquidGlassDialog.java`, `InboxFilter.java`, `InboxTabDock.java`):**
  - Hooked `MainTabFrameLayout.onLayout` (`pagerTop`) and `onMeasure` (`pagerHeight`) so when Full-Bleed mode is ON, `pager` starts at `y = 0` and fills the entire frame top-to-bottom while `zalo_action_bar` and the bottom dock float above it (`translationZ = 5dp`, staying below `maintab_tip_container`'s `8dp`).
  - Offset `InboxTabDock` cleanly beneath the floating top search capsule (`actionBarHeight + 4dp`), enabling continuous live backdrop refraction over scrolling conversation rows while `ensureListClearsDock` keeps Row 0 unobstructed at rest.
  - Upgraded `KAZEXOR_PRISM_AGSL` specular rim highlight to luminous dual-specular white rims, added 5th look preset `PRESET_IOS26_FLOATING` (`iOS 26 Nổi` / `iOS 26 Float`), expanded full-bleed dock width to `84%`, and applied smoked charcoal dark-glass tint with crisp white icons.

### C. Clean-Room Studio Video Call Beauty & Skin-Smoothing Engine (GPU OpenGL ES 2.0)
- **Design:** Replaces Zalo's 2014 hard-threshold green-channel box blur (`BLUR_OES_*`) and provides a live-adjustable GPU beauty engine for both local preview and outgoing WebRTC camera frames (`GlRectDrawer`, `ZRGBConverter`, `YuvConverter`), leaving remote incoming `YUV`/`RGB`/`BLACK` shaders untouched.
- **Implementation (`VideoCallBeautyFilter.java`, `EnhanceVideoCallsPatch.kt`, `ZaxorSettingsPage.java`):**
  - Hooked `org.webrtc.GlShader.<init>` (`rewriteFragmentShader`), `useProgram` (`onUseProgram(int)` directly after `GLES20.glUseProgram`), and `release` (`onDeleteProgram(int)` directly before `GLES20.glDeleteProgram` to prevent recycled program-ID collisions).
  - Implemented smooth elliptical YCbCr skin-probability masking (zero harsh boundaries, protects eyes/brows/teeth/white backgrounds), 12-tap dual-ring edge-preserving bilateral skin smoothing, filmic soft-knee radiance lift, subtle rosé glow, studio warmth grading, and selective non-skin eye/feature clarity sharpening.
  - Preserved all stock required uniforms (`oes_tex`, `exposureValue`, `viewWidth`, `viewHeight`, `cornerRadius`) and corner/circle clips so `GlShader.getUniformLocation` never throws.
  - Added interactive Liquid Glass **Video Call Beauty Studio (GPU)** dialog under X0R Settings (`Calls`) with 6 studio presets, 5 live sliders, auto-enable toggle (opt-in `default = false`), and native shader replacement toggle (`default = true`).

## 2. Verification Matrix
- `:extensions:zalo:test` (including new `MapsMicroGTest` 16KB ELF tests, `GlassConfigTest` `PRESET_IOS26_FLOATING` + 84% full-bleed tests, `VideoCallBeautyFilterTest` GLSL rewrite & uniform preservation tests): **PASS**
- `:patches:test` (including updated `ZaloExtensionSyncTest` contract assertions): **PASS**
- `:patches:checkAndroidApi` (AnimalSniffer API 26): **PASS**
- `:patches:buildAndroid` + `:patches:generatePatchesList`: **PASS**
- `scripts/portfolio_quality_gate.py --strict-warnings`: **PASS** (`blockers=0, warnings=0, so_16kb=1/1`)
- `scripts/provenance_attribution_gate.py --strict` + `test_provenance_attribution_gate.py`: **PASS** (`errors=0, warnings=0`, 8/8 tests OK)
- `scripts/localization_quality_gate.py --strict`: **PASS** (`errors=0, warnings=0`)
- `scripts/support_center_gate.py --strict`: **PASS** (`5/5 apps, errors=0, warnings=0`)
- `scripts/feature_gap_gate.py --strict`: **PASS** (`blockers=0, warnings=0`)
- `scripts/verify_return_hooks_audit.py --strict` + `scripts/bytecode_safety_gate.py --strict` + `scripts/aurora_performance_gate.py`: **PASS** (`HIGH=0`)
- Morphe CLI `--validate` against stock Zalo `26.12.01` (`zalo.apks` with `patches-1.107.0-dev.1.mpp`): **PASS** (`55/55` recommended modular Zalo patches applied, `FAILED=0`, `REBUILDING=true`)
- **Physical Device Status (`Rule 16`):** `REAL_DEVICE_TEST_REQUIRED` (ADB not connected locally; verify Location sharing on OPPO CPH2873 Android 17, opt-in Full-Bleed Liquid Glass toggle, and Video Call Beauty Studio on physical device after installing `dev` pre-release).
