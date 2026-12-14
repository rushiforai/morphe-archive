# Engineering Checkpoint — Google Photos 8.3.0.1035852144 Wave 26 Signature Apex (49 Patches / 56 Live Features)

- **Date:** 2026-12-14
- **Branch:** `dev`
- **Target Baseline:** `com.google.android.apps.photos` **`8.3.0.1035852144`** (`versionCode=52801743` `arm64-v8a` / `52801725` `universal`, `minSdk=24`, `targetSdk=37`)
- **Stock APK SHA-256:** `97285326CDE0A5D2D398F128E38603F6BB23B161AFB01C74277F8B113CD6B253` (`apksigner RC=0`, `11/11` 16 KB ELF)
- **Patched All-49 Clone APK SHA-256:** `43D6DACFD0BF8CA8BE468DF64F2B475A4744227B6B2FADDB8C25867DFE6C87FD`

## Wave 26 Signature Exclusive Additions (5 New Modular Patches -> 49 Total, 56 Live Features)

All 5 patches in `PhotosWave26SignatureApexPatches.kt` + `PhotosWave26SignatureEngine.java` are 100% original KazeXor clean-room implementations (`modified_by=0`, `0` hardcoded R8, `0` `X0R` prefixes, `0` external name collisions, Smart Recommended Defaults `default = true` / in-app `false`, strict `isApplied` Hub gating):

1. **`Smart backup grace window`** (`SMART_BACKUP_GRACE_WINDOW`) — Wired into `BackupQueue` (`PhotosHooks.filterBackupQueueListWithSpec`) to defer newly captured media for 15m / 1h / 6h / 24h so users can cull burst/blurry shots before cloud upload.
2. **`Quick share privacy & watermark profiles`** (`QUICK_SHARE_PROFILES`) — Wired into `PhotosHooks.sanitizeOutgoingIntent` with 4 live share profiles (`Original`, `Privacy Scrub`, `Compact <2MB`, `Copyright Stamp`).
3. **`Filename-to-EXIF date & GPS restorer`** (`FILENAME_EXIF_DATE_GPS_RESTORER`) — Deterministic timestamp parser for `PXL_*`, `IMG_*`, `Screenshot_*`, `zalo_<epochMs>`, `FB_IMG_*` restoring accurate timeline dates.
4. **`Immich & WebDAV local NAS backup bridge`** (`IMMICH_WEBDAV_NAS_BRIDGE`) — Strictly validates HTTPS or private LAN endpoints (`192.168.*`, `10.*`, `172.16-31.*`, `.local`) for redundant self-hosted LAN backup mirroring.
5. **`Smart screenshot & receipt auto-expiry`** (`SMART_SCREENSHOT_AUTO_EXPIRY`) — Strictly excludes `DCIM/Camera`, scans expired Screenshots/Receipts older than 7/14/30/90 days for safe Android System Trash cleanup.

## Verification Evidence

| Check | Status | Evidence |
| :--- | :--- | :--- |
| `:extensions:photos:test` | **PASS** | `113/113` JUnit tests (`PhotosWave26SignatureApexTest` + `PhotosWave25EcosystemApexTest` + `PhotosExtensionLogicTest` + `PhotosWave24SovereignTest`) |
| `:patches:test` (`PhotosExtensionSyncTest`, `PatchNameOriginalityTest`) | **PASS** | `49` Photos patches / `56` features 1:1 sync (0 `X0R`); `622` total portfolio patches, `0` collisions, `0` raw reflection |
| `:patches:checkAndroidApi` (`AnimalSniffer` API 26) | **PASS** | `0` API 26 violations |
| `provenance_attribution_gate.py --strict` + 3 CI gates | **PASS** | `4/4 PASS` (`sources=1257`, `modified_by=0`, `patches=622`, `errors=0`, `warnings=0`) |
| Morphe CLI `--validate` (ALL `49/49` + Clone) | **PASS** | `49/49` applied, `0` failed, `SEVERE=0`, `47.7s`, `552` classes mutated |
| `dexdump -c` | **PASS** | `12/12` DEX `0` errors |
| Physical Device Live QA (`49d8c506`, Xiaomi 12T Pro `22081212G`, Android 15 SDK 35, `arm64-v8a`, rooted `/system/bin/su`) | **PASS** | `pm install -r -d` `Success` -> `ART verify` `Success` -> `HomeActivity` live (`PID=26405`) -> `PhotosSettingsActivity` rendered `v1.137.0-dev.16 • 8.3.0 • 120Hz`, **`35 / 56 tính năng đang bật`**, **`Hook 100%`**, `safeMode=false`, **`FINAL_49_FATALS_COUNT=0`** with all 12 Wave 25+26 features actively enabled. |
