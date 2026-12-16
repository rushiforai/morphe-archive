# Locket Widget 2.4.1 — Aqua Patches Implementation Plan & Status

> **Target App:** `com.locket.Locket` v2.4.1 (`com.locket.Locket_2.4.1-676_1arch_2dpi_24lang_6d2641c6273c93503ede064b41cac12a_apkmirror.com.apkm`)
> **Reference Repo:** `https://github.com/toidicakhia/morphe-app-patches`
> **WIP Branch:** `wip/locket-2.4.1` (pushed without triggering a release)

---

## Completed Implementation

### 1. Core Foundation, Firebase Cert Spoof & Aqua Settings
- `patches/src/main/kotlin/app/aqua/patches/shared/Constants.kt`: `COMPATIBILITY_LOCKET` for `com.locket.Locket` v2.4.1 (APKM).
- `patches/src/main/kotlin/app/aqua/patches/locket/LocketSettingsCore.kt`:
  - Initializes `LocketSettings`, wires `MainActivity` lifecycle (`onCreate`, `onResume`, `onNewIntent`).
  - Hooks `Lq85.<init>` Remote Config snapshot via `LocketConfigBridge`.
  - Adds "Aqua Settings" row in Profile -> Support.
  - Spoofs original Locket signing certificate SHA-1 (`187A27D3D7364A044307F56E66230F973DCCD5B7`) via `LocketCertDigestFingerprint` -> `LocketConfigBridge.sha1FromHex` so Firebase Auth / Google Sign-In work on re-signed APKs.
- `extensions/extension/src/main/java/app/aqua/extension/locket/settings/LocketSettings.java` & `LocketSettingsPage.java`: Material 3 dark Aqua Settings UI + JSON export/import.

### 2. Gold, Overlays, Ad-Free & Privacy Patches
- `patches/src/main/kotlin/app/aqua/patches/locket/LocketGoldAndUnlockPatch.kt` (**Unlock Locket Gold & Pro Features**): Gold unlock, local Gold badge state, hide Gold subscribe button, unlock all overlays/catch-up/share destinations, Year of the Horse icon.
- `patches/src/main/kotlin/app/aqua/patches/locket/LocketAdsAndPrivacyPatch.kt` (**Ad-Free & Privacy Suite**): Removes History ads & upsell clutter, blocks telemetry/Sentry screenshots (`LocketPrivacy.effectiveAttachScreenshot` avoiding `v0` register clobber), Ghost mode (Lockets & Chat), EXIF scrubbing (`LocketExifScrubber`), watermark removal, screenshot privacy (`FLAG_SECURE`), and keeping deleted Lockets in History cache.

### 3. Camera Pro, Extended GLES2 Film Filters & iOS-Style Photobooth
- `patches/src/main/kotlin/app/aqua/patches/locket/LocketCameraProPatch.kt` (**Camera Pro, Film Filters & Photobooth**):
  - 60s video recording (`LocketRecordVideo`), high quality captures & silent shutter (`LocketCameraSettings`), uncropped blur-fit gallery photos (`LocketNoCropPhoto`).
  - Capture-time film grading (`LocketFilmStyle.applyCurrent`) on upload & draft writers.
  - CameraX `PreviewView.getSurfaceProvider` hook (`LocketPreviewWarp.wrapPreviewSurfaceProvider`) for live GPU preview.
- `extensions/extension/src/main/java/app/aqua/extension/locket/camera/LocketFilmStyle.java`:
  - Presets: `Original`, `Kodak Gold 200`, `Fuji Classic`, `Noir B&W`, `Golden Hour`, `Blue Hour`, `CCD / Y2K`, `Soft Glow`, `Fisheye`, plus `Leica M6`, `FunSaver`, `Polaroid 600`, `Instax Mini 12`, `Portra 400`, `CineStill 800T`, `Super 8`, `VHS`.
- `extensions/extension/src/main/java/app/aqua/extension/locket/camera/LocketPreviewWarp.java`:
  - Returns the stock CameraX `SurfaceProvider` completely untouched (preventing CameraX CXCP stalls/freezes).
  - Tracks `PreviewView` (`Lbpb;`) reference and registers an `OnLayoutChangeListener` + `ContextWrapper` unwrapping to keep `LocketCameraHud` in sync.
  - On API 33+ when `PreviewView` uses a `TextureView`, applies an AGSL `RuntimeShader` (`AGSL_FILM_SHADER`) `RenderEffect` directly on the `TextureView` (preserving alpha so transparent pixels never turn opaque black).
  - Never applies an opaque `RenderEffect` onto `PreviewView` itself when hosting a `SurfaceView`, preventing the `SurfaceView` punch-hole from blacking out; falls back to a subtle translucent tint in `LocketCameraHud` while keeping full capture-time grading in `LocketFilmStyle`.
- `extensions/extension/src/main/java/app/aqua/extension/locket/camera/LocketPhotobooth.java` & `LocketCameraHud.java`:
  - Mounts the HUD (`⏱` Timer pill, `✨` expandable retro camera carousel, 3x3 Grid overlay, and Photobooth capture overlay) onto `android.R.id.content` aligned to `PreviewView`'s live window bounds via `ViewTreeObserver`, so Compose UI layers never cover or wipe out custom controls and HUD hides automatically when navigating off-screen.
  - Dark Bottom Sheet drawer (`Kho Filter & Photobooth ♡`) with `⚙ Aqua` shortcut and 8 Photobooth themes (`dark`, `white`, `film35`, `noel`, `winter`, `birthday`, `pastel`, `gold`), manual shutter bar, `"✨ ĐANG RỬA ẢNH"` developing overlay, `PixelCopy` fallback for `SurfaceView` capture, and live frame switcher result dialog.

---

## Remaining / Next Verification on Device
- Verify live viewfinder + `⏱` timer pill + `✨` retro camera carousel + `"Aqua Settings"` row on target 2.4.1 (676) device:
  - Test switching between `Original`, `Kodak Gold 200`, `Noir B&W`, `Fisheye`, etc.
  - Test Photobooth multi-shot capture & strip/grid export.
- Note: `Locket+Widget_2.5.1_APKPure.xapk` (v2.5.1, versionCode 680) is present in the workspace root; current `Constants.kt` (`COMPATIBILITY_LOCKET`) and `LocketFingerprints.kt` still target v2.4.1 (676) and would need fingerprint updates before patching 2.5.1.

---

## Build & Patch Commands
```bash
# Build .mpp & verify Android API compatibility
JAVA_HOME=/home/aqua/tool/android-studio/jbr PATH=/home/aqua/tool/android-studio/jbr/bin:$PATH ./gradlew :patches:build

# Patch Locket 2.4.1.apkm
/home/aqua/tool/android-studio/jbr/bin/java -jar /home/aqua/.gemini/antigravity-cli/brain/daa09554-4175-4dda-aad2-6bb8ce528af6/scratch/morphe-cli.jar patch \
  --patches /home/aqua/work/source/aqua-patches/patches/build/libs/patches-1.14.2.mpp \
  --out /home/aqua/.gemini/antigravity-cli/brain/5b0bf650-ccfb-4be0-87a4-15718d9a7ef1/scratch/locket-2.4.1-patched.apk \
  /home/aqua/work/source/aqua-patches/com.locket.Locket_2.4.1-676_1arch_2dpi_24lang_6d2641c6273c93503ede064b41cac12a_apkmirror.com.apkm
```
