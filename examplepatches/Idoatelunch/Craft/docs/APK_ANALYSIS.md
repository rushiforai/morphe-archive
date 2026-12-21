# NeoFilm APK Analysis Report

This document records the verified static analysis of **NeoFilm — Vintage Film Camera** (`com.zerodev.neofilm`) performed before patch implementation. All classes, methods, fields, resources, and hashes below were extracted directly from the unmodified Play-signed distribution bundle using `apksigner`, `aapt2`, `apktool 3.0.3`, and `jadx 1.5.7`.

> **Historical scope:** This report describes the original NeoFilm 1.6.5 (build 52) analysis and initial patch-selection plan. It is retained as a record of that investigation, not as the current release feature list or an analysis of 1.6.6/1.7.1. For the released FilmCraft v1.4.0 targets and features, see [compatibility](COMPATIBILITY.md) and the [user guide](USER_GUIDE.md).

---

## 1. Package & Distribution Verification

| Property | Verified Value |
|---|---|
| **Application Name** | NeoFilm |
| **Package Name** | `com.zerodev.neofilm` |
| **Version Name** | `1.6.5` |
| **Version Code** | `52` |
| **Min SDK / Target SDK / Compile SDK** | `26` (Android 8.0) / `36` (Android 16) / `36` |
| **Distribution Format** | Split APK bundle (`.xapk`), `requiredSplitTypes="base__abi,base__density"` |
| **Supported Architectures (in obtained split)** | `arm64-v8a` (`config.arm64_v8a.apk`) |
| **Density Split** | `xxhdpi` (`config.xxhdpi.apk`) |

### File Integrity (SHA-256)

| Artifact (Local Git-Ignored `work/apk/`) | Size (bytes) | SHA-256 |
|---|---|---|
| `NeoFilm_-_Vintage_Film_Camera_1.6.5_APKPure.xapk` | `21,599,510` | `107922cd743ebd871d54e5352a0a047151d49373a62c26a46170afec49323cfb` |
| `com.zerodev.neofilm.apk` (base) | `16,383,590` | `c8d358c8590f78a265329722c46f1f6f042f970fec2e6396bf5fc750368446ec` |
| `config.arm64_v8a.apk` | `5,075,722` | `558faa34fa9528fd99d78c39f9623bf12f7de94b60e56a3cf4fe7690a3b8ddac` |
| `config.xxhdpi.apk` | `90,703` | `313ae0c087ee3525868f41097fbf65aed446dba9d2b84b94fbe5b5b9fd0f10de` |

### Signing Certificate & SourceStamp (`apksigner verify --verbose --print-certs`)

- **APK Signature Scheme:** v2 + v3 (Play App Signing) + Google SourceStamp verified across all splits.
- **Signer #1 DN:** `CN=Android, OU=Android, O=Google Inc., L=Mountain View, ST=California, C=US` (RSA 4096)
- **Signer #1 Certificate SHA-256:** `e7d22f43386f60054eb26320bd1a579a5a27c4403badca2c9e9f5b096490127f`
- **SourceStamp Certificate SHA-256:** `3257d599a49d2c961a471ca9843f59d341a405884583fc087df4237b733bbd6d`

---

## 2. Native Libraries & Permissions

### Native Libraries (`config.arm64_v8a.apk`)

No custom C/C++ image-processing engine is shipped; all native `.so` libraries belong to Jetpack / Google ML Kit dependencies:

- `libandroidx.graphics.path.so` — AndroidX Graphics Path
- `libbarhopper_v3.so` — Google ML Kit Barcode / QR scanner (used for `neofilm://recipe` QR sharing/import)
- `libdatastore_shared_counter.so` — AndroidX DataStore
- `libimage_processing_util_jni.so` — CameraX YUV/image conversion
- `libsurface_util_jni.so` — CameraX surface utilities

### Manifest Permissions & Components

- **Declared permissions:** `CAMERA`, `ACCESS_COARSE_LOCATION`, `ACCESS_FINE_LOCATION`, `INTERNET`, `ACCESS_NETWORK_STATE`, `WRITE_EXTERNAL_STORAGE` (`maxSdkVersion="28"`), `com.android.vending.BILLING`, `com.android.vending.CHECK_LICENSE`, `com.zerodev.neofilm.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`.
- **Single-Activity UI:** `com.zerodev.neofilm.MainActivity` (portrait-locked, `launchMode="singleTop"`, deep-link `neofilm://recipe`).
- **Application class:** `com.pairip.application.Application` (extends `com.zerodev.neofilm.NeoFilmApplication`).

---

## 3. Technical Architecture & Obfuscation

| Layer | Technology / Details |
|---|---|
| **Language** | Kotlin (coroutines, `StateFlow`/`MutableStateFlow`, value classes) |
| **UI Framework** | Jetpack Compose + Material 3 (single-activity navigation) |
| **Dependency Injection** | Hilt (`NeoFilmApplication` extends generated Hilt base `Lq9/j;`) |
| **Camera Stack** | CameraX (`ProcessCameraProvider`, `ImageCapture`, `Preview`, `ImageAnalysis`, `ExtensionsManager`) + Camera2 Interop (`Camera2CameraControl`, `Camera2CameraInfo`) |
| **Image Rendering** | OpenGL ES 3.0 shader (`FilmGlRenderer`, `FRAGMENT_SHADER_ES30`) + 12 bundled `33×33×33` `.cube` 3D LUTs + Kotlin multi-core CPU fallback & post-processing (`FilmToneEngine`) |
| **Persistence** | AndroidX DataStore Preferences (`SettingsRepositoryImpl`) + internal storage JSON/files (`FrameRepositoryImpl`, `UserPresetRepository`) + `SharedPreferences` (`neofilm_location_cache`) |
| **Metadata / Media** | `MediaStore.Images.Media`, `androidx.exifinterface.media.ExifInterface`, `FileProvider` |
| **Monetization & Integrity** | RevenueCat Purchases SDK + Google Play Billing `8.0.0`, Firebase Crashlytics, Google Play PairIP (`com.pairip.*`) |

### Obfuscation Profile

R8 minification preserves **all domain, data, camera, film, sound, sensor, and settings classes** under `com.zerodev.neofilm.data.*` with unobfuscated class, method, and field names. ViewModels, Compose screens, and utility classes are minified into short packages:

- `com.zerodev.neofilm.NeoFilmApplication` & `MainActivity` — unobfuscated.
- `com.zerodev.neofilm.data.camera.*` — `CameraManager`, `CameraManagerImpl`, `OpticalLensResolver`, `AuxiliaryCameraConfig`, `HighlightProtectionController`, camera enums (`AspectRatioMode`, `ViewfinderGridMode`, `CompositionGuideMode`, `ShutterSoundStyle`, `RawCaptureMode`, etc.).
- `com.zerodev.neofilm.data.film.*` — `FilmToneEngine`, `CustomRecipe`, `FilmPresets`, `FilmStockItem`, `LightLeakStyle`, `FilmFrameBorder`, `ExifMetadata`, `lut3d.FilmGlRenderer`, `lut3d.Lut3DManager`, `lut3d.Lut3DCatalog`.
- `com.zerodev.neofilm.data.sound.SoundManagerImpl` — unobfuscated `SoundPool` wrapper.
- `com.zerodev.neofilm.data.settings.SettingsRepositoryImpl` — unobfuscated DataStore repository.
- `s9.*` — Camera ViewModel (`s9.n1`), `CameraUiState` (`s9.j0`), coroutine collectors (`s9.m0`, `s9.t0`, `s9.w0`), capture triggers (`s9.d1`, `s9.b1`).
- `y9.*` — Settings modal (`y9.i0` root layout, `y9.h0` About group card, `y9.v`/`y9.y`/`y9.z`/`y9.c0`/`y9.d0`/`y9.g0` section cards).
- `x9.*` — Recipe Lab Compose UI (`x9.n`).
- `ba.*` / `ca.*` — Darkroom editor (`ba.o1` ViewModel, `ba.m1` export coroutine, `ba.h` `Context`-capturing `Function0` lambda switch).
- `ga.*` — Studio / Film Roll export (`ga.s`, `ga.l`).
- `pa.a` — Central MediaStore JPEG staging & EXIF utility (`pa.a.u` gallery save, `pa.a.v` share file, `pa.a.y` EXIF writer, `pa.a.n` view haptics).
- `b1.j` — Multi-case coroutine utility (case `9` handles Collage export to `Pictures/NeoFilm`).
- `b7.y7` / `b7.w7` — Shared Settings Compose widgets (`b7.y7.E` settings row, `b7.w7.a` Pro upgrade card).

---

## 4. Subsystems Deep Dive

### 4.1 Camera & Image-Processing Pipeline

1. **Lens & Session Management (`CameraManagerImpl`, `OpticalLensResolver`):**
   - Uses CameraX `ProcessCameraProvider` with Camera2 interop for manual ISO/shutter/focus (`ExposureMode.MANUAL`, `FocusMode.MF`), RAW DNG (`RawCaptureMode`), highlight protection, and vendor extensions (Night, Bokeh, HDR).
   - Multi-lens zoom switching resolves optical presets via `OpticalLensResolver` and applies zoom in `CameraManagerImpl.applyZoomConfiguration()` using `resolveHardwareZoomRatio`.
2. **Bundled 3D LUTs (`assets/luts/` — 12 files, 948 KB each):**
   - `Ccd_Digicam_33.cube`, `Cinematic_Chroma_33.cube`, `Fuji_Astia_33.cube`, `Fuji_Eterna_33.cube`, `Fuji_Provia_33.cube`, `Fx_Daily_33.cube`, `Neo_Classic_33.cube`, `Pastel_Cream_33.cube`, `Velvia_Dream_33.cube`, `Vibrant_Negative_33.cube`, `Vintage_Chrome_33.cube`, `Vintage_Vista_33.cube`.
3. **Film Rendering (`FilmToneEngine` + `FilmGlRenderer`):**
   - `FilmToneEngine.applyFilmFilter-1gAL6Lg(bitmap, colorMatrix, recipe, presetId, presetName, timestamp, exifMetadata, reusableBitmap, grainSeed, continuation)` dispatches to `FilmToneEngine$applyFilmFilter$2.invokeSuspend`.
   - Three internal execution branches:
     1. **Fast / Matrix path** (low-cost color matrix transforms)
     2. **OpenGL ES 3.0 path** (`FilmGlRenderer.INSTANCE.renderBitmap-VWy_544`, runs `FRAGMENT_SHADER_ES30`: exposure/WB/density → 3D LUT or 4×5 matrix → 1D RGB tone curves → vibrance/saturation/split toning → 8-channel HSL → vignette → procedural grain)
     3. **Multi-core CPU pixel path** (fallback and spatial halation/bloom/clarity/texture passes)
   - All three branches finish with the identical CPU post-processing chain before returning:
     1. `FilmToneEngine.applyStarlight(bitmap, starlight, presetId)`
     2. `FilmToneEngine.applyLightLeak(bitmap, lightLeakStyle, lightLeak)`
     3. `FilmToneEngine.applyDustAndScratches(bitmap, dust, seed)`
     4. Optional frame/border rendering via `Lpa/d;->a(...)` when `recipe.frameBorder != FilmFrameBorder.NONE`.

### 4.2 Local Preferences & State Persistence

`SettingsRepositoryImpl` persists **36 DataStore preference keys**, including:
- `selected_film_id`, `aspect_ratio_mode`, `viewfinder_grid_mode`, `composition_guide_mode`, `composition_guide_orientation`, `is_grid_enabled`, `is_level_enabled`, `is_focus_peaking_enabled`, `is_histogram_enabled`, `is_advanced_controls_enabled`, `is_hdr_mode_enabled`, `is_front_camera`, `ev_value`, `global_wb_temp`, `global_wb_tint`, `timer_seconds`, `reveal_style`, `raw_capture_mode`, `pro_exposure_mode`, `pro_selected_iso`, `pro_selected_shutter`, `pro_focus_mode`, `pro_manual_focus_distance`, `is_shutter_sound_enabled`, `shutter_sound_style`, `is_haptic_feedback_enabled`, `is_save_to_gallery_enabled`, `custom_stamp_text`, `shutter_button_style`, `lcd_counter_style`, `camera_body_finish`, `app_language`.

**Verified gaps in persistence:**
- **`zoomRatio` (`CameraManagerImpl.targetZoomRatio`, `s9.j0.I`)** is initialized to `1.0f` on every launch and never saved to DataStore.
- **`isFlashEnabled` (`CameraManagerImpl.isFlashEnabled`, `s9.j0.c`)** is initialized to `false` on every launch and never saved to DataStore.
- Notably, when the camera binds (`o0.m` and `da.m`), the ViewModel already reads `j0.I` (clamping it to `[j0.k(), j0.j()]`) and `j0.c`, forwarding them to `cameraManager.setZoomRatio(...)` and `cameraManager.setFlashEnabled(...)`.

### 4.3 Photo Export Pipeline

All MediaStore exports hardcode `"NeoFilm_*"` filenames and `"Pictures/NeoFilm"` relative path:

| Export Source | Class / Method | Hardcoded Name | Destination / Format |
|---|---|---|---|
| Camera Film Capture | `CameraManagerImpl$launchGalleryExport$1` → `pa.a.u` | `"NeoFilm_" + timestampMs + ".jpg"` | `Pictures/NeoFilm` (JPEG Q=95 + EXIF) |
| Camera Pro Capture | `CameraManagerImpl$saveProCapture$2` → `pa.a.u` | `"NeoFilm_" + timestampMs + ".jpg"` | `Pictures/NeoFilm` (JPEG Q=95 + EXIF) |
| Darkroom Save | `ba.m1` → `pa.a.u` | `"NeoFilm_Darkroom_" + timestampMs + ".jpg"` | `Pictures/NeoFilm` (JPEG Q=95 + EXIF) |
| Studio Export | `ga.l` → `pa.a.u` | `"NeoFilm_Export_" + timestampMs + ".jpg"` | `Pictures/NeoFilm` (JPEG Q=95 + EXIF) |
| Camera Unfiltered Fast Path | `CameraManagerImpl.takePhoto-PTBj8rc` | `"NeoFilm_" + currentTimeMillis` | `Pictures/NeoFilm` (JPEG) |
| RAW DNG Capture | `CameraManagerImpl$saveDngToMediaStore$2` | `"NeoFilm_" + currentTimeMillis + ".dng"` | `Pictures/NeoFilm` (`image/x-adobe-dng`) |
| Collage Export | `b1.j` (case `9`) | `"NeoFilm_Collage_" + currentTimeMillis` | `Pictures/NeoFilm` (JPEG Q=99) |
| Recipe Card PNG | `m0.a` | `"NeoFilm_Recipe_" + currentTimeMillis + ".png"` | `Pictures/NeoFilm` (PNG) |

Centralizing customization inside `pa.a.u` covers four major export paths simultaneously, while additional small hooks in `CameraManagerImpl$saveDngToMediaStore$2`, `CameraManagerImpl.takePhoto-PTBj8rc`, and `b1.j` cover RAW DNG, unfiltered captures, and collages.

### 4.4 Film Recipe System

`com.zerodev.neofilm.data.film.CustomRecipe` is an unobfuscated 46-field Kotlin data class storing tone (`exposure`, `contrast`, `highlights`, `shadows`, `whites`, `blacks`, `dehaze`, `clarity`, `texture`), emulsion (`styleTone`, `styleColor`, `intensity`, `lutIntensity`, `fade`, `density`), color (`temp`, `tint`, `vibrance`, `saturation`, `hslAdjustments`, tone curves, split-toning), effects (`grain`, `halation`, `bloom`, `starlight`, `vignette`, `lightLeak`, `lightLeakStyle`, `dust`), framing (`frameBorder`, `customStampText`, `customExhibitionStampText`, `cropAspectRatio`, crop bounds).

---

## 5. Technical Challenges & Security Integrity Notes

1. **Google Play PairIP License Protection (`com.pairip.*`):**
   - `AndroidManifest.xml` declares `android:name="com.pairip.application.Application"`, which runs `com.pairip.licensecheck.LicenseClient.checkLicense(context)` in `attachBaseContext`.
   - When `InstallSourceInfo.getInstallingPackageName()` is not `"com.android.vending"`, PairIP binds to Play Store's `ILicensingService` (`com.android.vending.licensing.ILicensingService`) to check whether the signed-in Google account owns a license for `com.zerodev.neofilm`.
   - **FilmCraft integration:** The existing build 52 compatibility patch targets the rights-holder-authorized NeoFilm `1.6.5` PairIP checks. The device checklist covers startup and regression checks for RevenueCat, Play Billing, and NeoFilm Pro entitlements. [Mac mini validation checklist](PAIRIP_VALIDATION.md)
2. **Split APK Bundle (`.xapk`):**
   - NeoFilm ships split APKs (`base` + `config.arm64_v8a` + `config.xxhdpi`). Morphe Desktop / Morphe Manager natively merges `.xapk` bundles during patching into a single installable APK.
3. **Jetpack Compose Slot-Table Safety:**
   - R8-minified Compose functions (`y9.h0`, `y9.i0`, `x9.n`) maintain strict runtime composer group tables (`V()` / `p()`). Any UI modification must never imbalance composer groups or inject mismatched slot-table keys.
4. **R8 Minification Resilience:**
   - Avoid hardcoding short R8 identifiers (`pa.a`, `s9.n1`, `y9.h0`, `ba.h`) in patch bytecode. Instead, resolve classes, methods, and fields dynamically via Morphe `Fingerprint` string/resource/method-call filters.

---

## 6. Feature Audit & Patch Selection Plan

| Proposed Feature | Already in NeoFilm 1.6.5? | Verdict & Implementation Plan |
|---|---|---|
| **Customize camera feedback** | Partially (on/off + 4 styles; volume/pitch hardcoded `1.0f`, reload sound always on) | **Implement (Patch #1 — Workflow Validation):** Hook `SoundManagerImpl` to add configurable shutter volume, playback pitch/speed, and optional reload-sound mute. |
| **Custom export filenames** | No (hardcoded `NeoFilm_<epochMs>`) | **Implement (Patch #2 — High-Value Generic):** Hook `pa.a.u`, `saveDngToMediaStore$2`, `takePhoto`, `b1.j`, plus active preset tracking (`FilmToneEngine`, `SettingsRepositoryImpl`). Supports date/time/preset/seq/source placeholders, custom subfolder, and JPEG quality. |
| **Remember camera preferences** | Mostly (36 DataStore keys exist), **except** zoom ratio & flash toggle reset every launch | **Implement (Patch #3 — High-Value Generic):** Persist & restore zoom ratio (clamped to hardware range) and flash state across launches in `CameraManagerImpl` & `s9.n1`, resetting cleanly on "Reset All Settings". |
| **Camera information** | No | **Implement (Patch #4 — High-Value Generic):** Make Settings → About → `VERSION` row clickable (`v1.6.5 • Camera Info`) to launch a dark vintage-themed `CameraInfoDialog` reporting real Camera2 logical/physical sensors, focal lengths, apertures, hardware levels, RAW/manual capabilities, ISO/shutter ranges, resolutions, and Camera2 Extensions, with Copy Report button. |
| **Analog imperfections** | Partially (deterministic static dust only when `dust > 0`, 4 static light leaks) | **Implement (Patch #5 — Creative):** Hook `FilmToneEngine$applyFilmFilter$2` right before frame-border rendering on all 3 render branches to apply subtle, configurable organic film aging (per-shot emulsion color drift, natural micro-dust/fibers, asymmetric edge patina, subtle vintage optical corner falloff) reusing NeoFilm's bitmap pipeline. |
| **Advanced composition guides** | Largely built-in (6 grids: Thirds, Golden Ratio, Golden Spiral, Diagonals, Square + 9 composition guides + horizon level) | Deferred — already comprehensive natively. |
| **Cleaner interface** | Minimal chrome (`ProBanner` card + Rate/Update rows in Settings) | Deferred for initial 5-patch release to avoid touching monetization banners unnecessarily. |
| **Film recipe randomizer** | No | Deferred for future milestone (Compose Recipe Lab `x9.n` is 3,093 lines of heavily R8-inlined lambdas; prioritize reliable non-fragile patches first). |
| **Preset comparison** | Partial (Darkroom hold-to-compare with original) | Deferred for future milestone (requires complex dual-render Compose split view inside obfuscated Darkroom UI). |
| **Customizable viewfinder** | Partial (Settings already toggles grid, guides, level, histogram, focus peaking, advanced controls) | Deferred — most viewfinder overlays are already configurable in native Settings. |
