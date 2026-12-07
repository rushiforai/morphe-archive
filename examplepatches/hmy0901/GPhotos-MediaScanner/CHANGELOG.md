# Changelog

All notable changes to **GPhotos-MediaScanner** are documented in this file.

## [v1.1.0] - 2026-12-03

### Fixed
- **Resolved Issue #1 (Main-page freeze after changing Backup Folder Settings)**:
  - Replaced coarse `synchronized` locks in `MediaScannerDatabase` with `ReentrantReadWriteLock` plus a lock-free `ConcurrentHashMap` / immutable UI snapshot cache (`queryMediaStoreNonBlocking`, `queryMediaStoreWithBundleNonBlocking`, `getActiveRecordByIdFast`).
  - Moved `File.exists()` disk checks in `findMovedOrRenamedCandidate()` strictly outside all database locks.
  - Added a 2-second permission cache (`MediaScannerConfig.PERMISSION_CACHE_TTL_MS`) to eliminate repeated `SharedPreferences` / Binder IPC on Main Thread permission queries.
  - Isolated custom/volume filesystem root scanning (`getActiveFilesystemScanRoots`), initial scans, and SAF cache materialization away from the Main UI thread; debounced `HomeActivity.onStart()` resume scans (`30s` debounce + `1.5s` settle delay) and throttled background `ContentResolver.notifyChange` bursts (`5s`).

### Added
- **200MB Backup File Size Limit Bypass (`bypass200MbLimit` Patch Option, default `true`)**:
  - Structural bytecode hook locates Dalvik `CONST_WIDE` / `CONST_WIDE_32` `209715200L` (`0xC800000L`, 200 MiB) size-threshold checks in comparison/getter/field-init contexts and raises them to 10 GiB (`10737418240L`), excluding library/extension prefixes.
  - Enforces matching `209715200L` vs. 10 GiB size limits inside `FileSystemAndSafScanner` and `MediaScannerConfig.isWithinBackupSizeLimit()`.
  - Gracefully skips the bytecode hook with a diagnostic log message (without failing the patch) if a target Google Photos build uses server-side flags instead of hardcoded literals.
- **Custom Scan Folders Patch Option (`customScanRoots`, default `""`)**:
  - Supports semicolon- or newline-separated custom directory paths injected into `MediaScannerConfig.getPatchConfiguredRoots()`.
- **Version-Agnostic Patch Metadata & Hardened Fingerprints**:
  - Removed pinned Google Photos `AppTarget` version locks in `IndependentMediaScannerPatch` (primary verified baseline: `7.92.0.977185651` / `7.92.x`), hardened framework/literal fingerprints with `onResume()` fallback and graceful permission-guard fallback, and added automated regression Scenarios 20–22.

> **Preserved Pre-Release**: `release/patches-1.0.0.mpp` (`v1.0.0-beta.1`, SHA-256 `1a01459b8d9ceaade9ce3303269984588dcc6f9173b39dbbff4c3fe80024478e`) remains untouched in the repository and Git tag `v1.0.0-beta.1`.

## [v1.0.0-beta.1] - 2026-12-03

### Release Artifact (Preserved Tested Baseline)
- **File**: `patches-1.0.0.mpp` (`743,153` bytes)
- **SHA-256**: `1a01459b8d9ceaade9ce3303269984588dcc6f9173b39dbbff4c3fe80024478e`
- **Release Type**: Public Pre-Release

### Added
- **Independent Media Scanner Extension** (`extensions/gphotos-mediascanner.mpe`, namespace `app.morphe.extension.gphotos.mediascanner`):
  - Direct filesystem traversal across primary storage (`DCIM`, `Pictures`, `Movies`), secondary/USB/SD volumes via `StorageManager` and FYT UIS7862 mount points (`/storage/sdcard1`, `/storage/usb0`, `/storage/usb1`, `/storage/usbotg`), app external media directories, custom scan roots (`/sdcard/DCIM/.morphe_scanner_roots.txt` and `SharedPreferences`), and persisted Storage Access Framework (SAF) DocumentTree URIs.
  - Bounded-memory (`O(1)`) pure-Java metadata extraction (JPEG EXIF/SOF, PNG IHDR, WebP VP8/VP8L/VP8X, HEIC/HEIF `ispe`/`irot`, GIF, BMP, TIFF/DNG, random-access MP4/MOV `moov`/`mvhd`/`tkhd`) with Android framework fallbacks and 64-bit FNV-1a content identity hashing for rename/move `_id` preservation.
  - Persistent private SQLite `MediaStore.Files` mirror (`morphe_gphotos_media_scanner.db`) compatible with Android 10's SQLite 3.22.0 and newer, supporting full SQL queries, keyset pagination `(date_modified, _id) <= (?, ?)`, `generation_modified` incremental updates, Android 10 inline `sortOrder LIMIT`, and Android 11+ `Bundle` queryArgs.
  - Runtime `MediaStoreBridge` intercepting `ContentResolver` media queries, stream/descriptor openers (`openInputStream`, `openFileDescriptor`, `openAssetFileDescriptor`), `getType`, and media read permission checks, plus background periodic scanning and `app.morphe.gphotos.ACTION_RESCAN` broadcast support.
- **Bytecode & Resource Patch** (`IndependentMediaScannerPatch`):
  - Supports both `com.google.android.apps.photos` and `app.morphe.android.apps.photos` across verified Google Photos versions (`7.92.0.977185651`, `7.96.0.996044120`, target alignment `7.98.0.1001971222`, and version-agnostic `null`).
  - Zero-conflict coexistence with all Google Photos patches from `rushiranpise/morphe-patches v1.23.1` (verified across Configurations `A`–`E` in both execution orders).
  - Idempotently ensures optional `android.permission.MANAGE_EXTERNAL_STORAGE` in `AndroidManifest.xml` for Android 11–15+ FUSE compatibility while requiring only standard storage permissions on Android 10.
- **Validation & Documentation**:
  - 19-scenario automated JUnit 5 validation suite (`IndependentMediaScannerValidationTest`).
  - Live emulator verification on Android 10 (API 29, `sqlite3 3.22.0`) and Android 15 (API 35) with empty native `MediaStore`.
  - User-confirmed physical-device validation on **FYT L6315 UIS7862 (Android 10 / API 29)** with patched Google Photos + MicroG: **USB external storage video discovery (PASS)** and **actual Google Photos cloud backup of USB video files (PASS)**.
  - Complete English and Traditional Chinese documentation, technical reports, license notices (`LICENSE`, `NOTICE`, `THIRD_PARTY_NOTICES.md`), and GitHub Actions CI workflow.

### Known Issues
- **Main-page freeze after changing backup folder settings**: After modifying backup folder settings and navigating back to the Google Photos main page, the app may freeze. Removing Google Photos from recent tasks and reopening it restores normal operation. Root cause is not yet confirmed and is intentionally left unfixed in `v1.0.0-beta.1` to preserve the verified real-device working baseline.
