# Runtime Validation & End-to-End Scorecard Report

## 1. Separated Validation Status Scorecard

| Validation Stage | Status | Evidence Summary |
| :--- | :---: | :--- |
| **COMPILE** | **PASS** | `./gradlew buildAndroid` built `patches/build/libs/patches-1.0.0.mpp` (`743,153` bytes, SHA-256 `1a01459b8d9ceaade9ce3303269984588dcc6f9173b39dbbff4c3fe80024478e`) containing `classes.dex` (`dex 038`) and `extensions/gphotos-mediascanner.mpe` (`dex 035`), verified loadable via `loadPatchesFromJar`. |
| **PATCH APPLICATION** | **PASS** | `morphe-patcher 2.4.0` applied `patches-1.0.0.mpp` onto Google Photos `v7.92.0.977185651` and `v7.96.0.996044120` (`95` classes patched, `59` extension classes injected), verified APK Signature Scheme v2 for Android 10 (`API 29`), and passed all 5 compatibility configurations (`A`–`E`) with `rushiranpise-patches-1.23.1.mpp` in both execution orders. |
| **INSTALLATION** | **PASS** | Installed signed patched APK (`app.morphe.android.apps.photos`) alongside MicroG (`app.revanced.android.gms`) on Android 10 (`API 29`, side-by-side with preinstalled stock `com.google.android.apps.photos`), Android 15 (`API 35`), and physical **FYT L6315 UIS7862 (Android 10 / API 29)** head unit with `0` install errors and `0` ART verifier errors. |
| **MEDIA DISCOVERY** | **PASS** | Verified in 17 automated validation scenarios, on live Android 10 (`API 29`) & Android 15 (`API 35`) emulators with empty native `MediaStore` (`No result found.`), and confirmed on physical **FYT L6315 UIS7862 (Android 10)** for **USB external storage video files**. |
| **GOOGLE PHOTOS INTEGRATION** | **PASS** | On live Android 10 (`API 29`) & Android 15 (`API 35`) emulators with empty native `MediaStore`, Google Photos' `media_store_extension` computed 20-byte SHA-1 fingerprints (`dedup_key`), populated `local_media` and `media`, preserved `rushiranpise` `Fix DCIM folder classification` (`DCIM/Camera` -> `in_camera_folder=1`; `DCIM/Dashcam` -> `in_camera_folder=0`), and propagated live add, rename (stable ID), and delete events. |
| **BACKUP QUEUE** | **PASS (Physical Device)** | Automated local backup preprocessor tests (`bylm.c`, `bylm.d`, `byjh.a`, `bxwp.c`) passed; real-device backup queueing confirmed by user on physical **FYT L6315 UIS7862 (Android 10 / API 29)** with MicroG. *(Emulator sessions remain unsigned, where signed-out `gphotos-1.db` has `backup_queue=0`.)* |
| **VERIFIED CLOUD UPLOAD** | **PASS (Physical Device)** | User-confirmed on physical **FYT L6315 UIS7862 (Android 10 / API 29)** with existing patched Google Photos + MicroG: **USB external storage video discovery: PASS; actual Google Photos cloud backup of USB video files: PASS.** *(Automated CI/emulator runs do not use personal credentials or transmit personal media.)* |

---

## 2. User-Confirmed Physical-Device Validation (FYT L6315 UIS7862)

- **Device**: FYT L6315 UIS7862 automotive head unit
- **OS**: Android 10 (API 29)
- **Tested Patch Bundle**: `release/patches-1.0.0.mpp` (SHA-256 `1a01459b8d9ceaade9ce3303269984588dcc6f9173b39dbbff4c3fe80024478e`)
- **App Environment**: Existing patched Google Photos (`app.morphe.android.apps.photos`) with MicroG (`app.revanced.android.gms`)
- **Confirmed Results**:
  - **USB external storage video discovery**: **PASS**
  - **Actual Google Photos cloud backup of USB video files**: **PASS**
- **Known Issue Observed on Physical Device**:
  - After changing backup folder settings and returning to the Google Photos main page, the application may freeze.
  - **Workaround**: Remove Google Photos from recent tasks and reopen it; normal operation is restored.
  - **Root Cause Status**: Not yet confirmed. Intentionally left unpatched in `v1.0.0-beta.1` to preserve the verified working baseline for future debugging.

---

## 3. Live Android 10 (API 29) Emulator Validation Evidence

- **Emulator Environment**: `morphe_gphotos_api29_avd` (Android 10 / API 29, `google_apis`, `x86_64`, `sqlite3 3.22.0`)
- **Side-by-Side Coexistence**: Stock `com.google.android.apps.photos` (`/system/product/app/Photos/Photos.apk`) remained intact and unaffected after installing `app.morphe.android.apps.photos`.
- **Permissions**: Standard Android 10 permissions only (`READ_EXTERNAL_STORAGE`, `WRITE_EXTERNAL_STORAGE`, `ACCESS_MEDIA_LOCATION`). No root and no `MANAGE_EXTERNAL_STORAGE` required.
- **Native MediaStore Pre-Launch Check**:
  ```text
  $ adb shell content query --uri content://media/external/file --projection _id:_display_name --where "_display_name LIKE 'FYT_%'"
  No result found.
  ```
- **Live Logcat & Incremental Operations**:
  ```text
  11-21 03:37:31.728  7007  7007 I MorpheMediaScanner: Initializing Morphe Google Photos Independent Media Scanner
  11-21 03:37:32.034  7007  7080 I MorpheMediaScanner: Completed ScanSummary{scanId=2, added=4, updated=0, moved=0, deleted=0, unchanged=0, skippedInvalid=0, totalActive=4, elapsedMs=217}
  11-21 03:38:01.565  7007  7080 I MorpheMediaScanner: Completed ScanSummary{scanId=5, added=1, updated=0, moved=1, deleted=0, unchanged=2, skippedInvalid=0, totalActive=4, elapsedMs=142}
  ```
- **AndroidRuntime / SQLiteLog Errors**: Empty (`0` crashes, `0` ART verifier errors, `0` SQLite 3.22.0 errors).
- **Live UI Screenshot**: [`reports/emulator-api29-runtime.png`](emulator-api29-runtime.png)

---

## 4. Live Android 15 (API 35) Emulator Validation Evidence

- **Emulator Environment**: `morphe_gphotos_avd` (Android 15 / API 35, `google_apis`, `x86_64`, WHPX accelerated)
- **Installed Packages**:
  - `app.revanced.android.gms` (`microg-7.2.1.apk`) -> `Success`
  - `app.morphe.android.apps.photos` (`GooglePhotos-v7.92.0.977185651-Morphe-MediaScanner-signed.apk`) -> `Success`
- **Synthetic Media Staged Bypassing Native MediaStore (`/data/media/0/`)**:
  - `/sdcard/DCIM/Camera/FYT_CAM_001.jpg` (`4032x3024`, JPEG)
  - `/sdcard/DCIM/Camera/FYT_CAM_002.jpg` (`1920x1080`, JPEG)
  - `/sdcard/DCIM/Dashcam/FYT_DASHCAM_001.mp4` (`1920x1080`, `7500 ms`, MP4)
  - `/sdcard/Pictures/HeadUnit/FYT_SCREEN_001.png` (`1280x720`, PNG)
- **Live Logcat Output (`MorpheMediaScanner`)**:
  ```text
  11-21 03:22:30.583  3166  3166 I MorpheMediaScanner: Initializing Morphe Google Photos Independent Media Scanner
  11-21 03:22:31.278  3166  3310 I MorpheMediaScanner: Completed ScanSummary{scanId=3, added=4, updated=0, moved=0, deleted=0, unchanged=0, skippedInvalid=0, totalActive=4, elapsedMs=578}
  11-21 03:22:31.590  3166  3310 I MorpheMediaScanner: Completed ScanSummary{scanId=4, added=0, updated=0, moved=0, deleted=0, unchanged=4, skippedInvalid=0, totalActive=4, elapsedMs=291}
  ```
- **Pulled `gphotos-1.db` -> `local_media` (`count=4`) & `media` (`count=4`)**:
  | `_id` | `dedup_key` | `content_uri` | `filepath` | `folder_name` | `bucket_id` | `in_camera_folder` | `width` | `height` |
  | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
  | `1` | `0CTYIOdTfA9SK4vdHs44lkII99I` | `content://media/external/images/media/900000004` | `/storage/emulated/0/Pictures/HeadUnit/FYT_SCREEN_001.png` | `HeadUnit` | `-326717596` | `0` | `1280` | `720` |
  | `2` | `lA0y34m7jgRM81N_oJRtI0HvLZ8` | `content://media/external/video/media/900000003` | `/storage/emulated/0/DCIM/Dashcam/FYT_DASHCAM_001.mp4` | `Dashcam` | `-1500235605` | **`0`** | `1920` | `1080` |
  | `3` | `uFVjRIxC5Cp_y2_qp1j6scK92X4` | `content://media/external/images/media/900000002` | `/storage/emulated/0/DCIM/Camera/FYT_CAM_002.jpg` | `Camera` | `-1739773001` | **`1`** | `1920` | `1080` |
  | `4` | `Ne6AfKYKEeANmJQfgPwShWErf7I` | `content://media/external/images/media/900000001` | `/storage/emulated/0/DCIM/Camera/FYT_CAM_001.jpg` | `Camera` | `-1739773001` | **`1`** | `4032` | `3024` |
- **Live UI Screenshot**: [`reports/emulator-gphotos-runtime.png`](emulator-gphotos-runtime.png)
