# GPhotos-MediaScanner — Installation & Usage Guide (English)

## 1. Overview

**GPhotos-MediaScanner** (`patches-1.0.0.mpp`) is an independent local media scanner patch bundle (compatible with Morphe) for **Google Photos** (`com.google.android.apps.photos` / `app.morphe.android.apps.photos`).

On **FYT L6315 UIS7862 Android 10 head units**, removable USB/SD drives, dashcam folders, or Android devices where the native `MediaStore` database is empty, stale, or broken, Google Photos cannot see or back up unindexed media. This patch injects an independent filesystem & Storage Access Framework (SAF) scanner plus a SQLite-backed `MediaStoreBridge` directly into Google Photos so it can:

- Discover photos and videos across `DCIM`, `Pictures`, `Movies`, removable USB/SD volumes, custom roots, and SAF document trees without relying on Android's native `MediaStore`.
- Coexist cleanly (`0` conflicts) with Google Photos patches from [`rushiranpise/morphe-patches`](https://github.com/rushiranpise/morphe-patches) (`Fix DCIM folder classification`, `Enable DCIM folders backup control`, `GmsCore support`, `Spoof features`, `Change package name`, `AMOLED dark theme`, `Custom branding`).
- Feed discovered items into Google Photos' native `local_media` database and cloud backup pipeline (verified on physical FYT L6315 UIS7862 Android 10 hardware with MicroG for USB external storage video discovery and actual cloud backup).

---

## 2. Requirements

1. **Android Version**: Android 10 (API 29, primary target including FYT L6315 UIS7862 head units) through Android 15+ (API 35+).
2. **Root Access**: **Not required**.
3. **Patching Tool**: Morphe Manager on Android (`v1.35.0` or newer) or Morphe Patcher CLI on desktop.
4. **Google Account Support (Non-Root Renamed Package `app.morphe.android.apps.photos`)**: MicroG / ReVanced GmsCore (`app.revanced.android.gms`, e.g., `v7.2.1` or newer).
5. **Storage Permissions**:
   - **Android 10 (API 29)**: Standard Storage permission (`READ_EXTERNAL_STORAGE` / `WRITE_EXTERNAL_STORAGE`) is sufficient. `MANAGE_EXTERNAL_STORAGE` is **not** required on Android 10.
   - **Android 11–15+**: Standard media/storage permissions; optionally grant All Files Access (`MANAGE_EXTERNAL_STORAGE`) or a persisted SAF DocumentTree if the ROM's MediaProvider FUSE hides unindexed files.

---

## 3. Installation Steps (Morphe Manager)

1. **Subscribe via Morphe Auto-Update Source (Recommended) or Download Manually**:
   - **Auto-Update URL** (paste into **Morphe Manager** → **Settings** → **Patch Sources**):
     ```text
     https://github.com/hmy0901/GPhotos-MediaScanner/releases/latest/download/patches-bundle.json
     ```
   - Or download `patches-1.1.0.mpp` and `SHA256SUMS-v1.1.0.txt` manually from the [GitHub Releases page (`v1.1.0`)](https://github.com/hmy0901/GPhotos-MediaScanner/releases/tag/v1.1.0) and verify the SHA-256 checksum matches:
     ```text
     0bee20cdd59fd048b206152e13dd171eb5344f27a3eb265bfde4d2b1f7436c1e  patches-1.1.0.mpp
     ```
2. **Obtain a Legitimate Google Photos APK**:
   - Primary verified baseline: `7.92.0.977185651` (`7.92.x`, versionCode `52372370`); also verified on `7.96.0.996044120` (`52514927`). Starting in `v1.1.0`, the patch is version-agnostic (`version = null`).
   - Supports patching both an unpatched `com.google.android.apps.photos` APK (combined with `rushiranpise/morphe-patches`) and an already-patched `app.morphe.android.apps.photos` APK.
3. **Import / Enable `GPhotos-MediaScanner`**:
   - Ensure the `GPhotos-MediaScanner` source is active in Morphe Manager (optionally alongside `rushiranpise/morphe-patches`).
4. **Select Patches & Patch APK**:
   - Select your Google Photos APK and ensure **`Independent media scanner`** is enabled (along with your desired `rushiranpise` patches such as `Fix DCIM folder classification`, `Enable DCIM folders backup control`, `GmsCore support`, `Spoof features`, and `Change package name`).
   - Patch and install the resulting APK. When package renaming is enabled (`app.morphe.android.apps.photos`), it installs safely side-by-side without modifying stock `com.google.android.apps.photos` or its data.
5. **Grant Permissions & Configure Backup**:
   - Grant Storage / Photos & Videos permission to the installed app.
   - Sign into your Google account via MicroG and select the folders you want backed up.

> **Known Issue (`v1.0.0-beta.1`)**: After changing backup folder settings and returning to the Google Photos main page, the app may freeze. **Workaround**: Remove Google Photos from recent tasks and reopen it; normal operation resumes immediately. (Root cause is not yet confirmed.)

---

## 4. Custom Scan Roots & Manual Rescan (Head Units / ADB)

The scanner runs automatically in the background on app start/resume and every 45 seconds without blocking the UI thread.

### Option A: Config File (`/sdcard/DCIM/.morphe_scanner_roots.txt`)
Create a plain text file with one absolute directory path per line:
```text
/storage/usb0/DVR
/storage/sdcard1/DCIM/Dashcam
/storage/emulated/0/Download/Telegram
```

### Option B: ADB Broadcast Commands
- **Trigger immediate incremental scan**:
  ```bash
  adb shell am broadcast -a app.morphe.gphotos.ACTION_RESCAN -p app.morphe.android.apps.photos
  ```
- **Trigger full metadata rescan**:
  ```bash
  adb shell am broadcast -a app.morphe.gphotos.ACTION_RESCAN -p app.morphe.android.apps.photos --ez full_scan true
  ```
- **Add a custom filesystem scan root**:
  ```bash
  adb shell am broadcast -a app.morphe.gphotos.ACTION_RESCAN -p app.morphe.android.apps.photos --es add_root "/storage/usb0/DCIM"
  ```
- **Add a persisted SAF DocumentTree URI**:
  ```bash
  adb shell am broadcast -a app.morphe.gphotos.ACTION_RESCAN -p app.morphe.android.apps.photos --es add_saf_uri "content://com.android.externalstorage.documents/tree/primary%3ADCIM"
  ```
