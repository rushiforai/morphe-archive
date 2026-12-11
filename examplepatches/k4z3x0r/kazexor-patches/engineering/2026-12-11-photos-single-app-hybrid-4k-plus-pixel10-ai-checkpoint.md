# Engineering Checkpoint — Google Photos X0R Single-App Hybrid Split-Identity Engine (4K Original Unlimited + Pixel 10 Pro XL AI)

- **Date:** 2026-12-11
- **Branch:** `dev`
- **Target APK:** `com.google.android.apps.photos` `8.3.0.1035852144` (`photos.apks`, 4-split universal)
- **Physical Device:** Xiaomi 12T Pro (`49d8c506`, `22081212G`, Android 15 / SDK 35, `arm64-v8a`)

## 1. Bytecode Discovery & Clean-Room Split-Identity Architecture

Full `dexdump -d` analysis of official Google Photos `8.3.0.1035852144` revealed two structurally separable identity paths:
1. **Backup / Upload / Storage / Offer / GMS Path (`MUST stay 100% pure Pixel XL 2016`):**
   - `BackupSession` (`Luht;`), `PixelOfferDetailProvider` (`Lbbev;`), and `PackageManager.hasSystemFeature(...)` (`Lbbee;` / `Lapln;`) resolve `PixelGeneration` (`Lbbeb;`) in reverse chronological order (`Collections.reverse`), returning `PIXEL_2016` (`NEXUS_PRELOAD`, `unlimitedStorage = true`) ONLY when all 2017–2027 `PIXEL_*` system features are suppressed.
   - All storage/quota/offer/onboarding/G1 classes (`Lwjt;`, `Lwvs;`, `Lbbev;`, `Lacnp;`, `Lacob;`, `Lacop;`, `Lacpa;`, `Ltsn;`, `Ltyp;`, `Lwpm;`, `Lxkk;`, `Lbfwx;`, `PixelOfferReceiver`) read `Build.*` and/or `PixelGeneration.unlimitedStorage` (`Lbbeb;.w`).
2. **AI Editor / On-Device ML / Pixel Pro Path (`Upgraded dynamically to PIXEL_2025 / Pixel 10 Pro XL mustang`):**
   - On-device AI and Editor classes (`Laxfo;`, `Laxtc;` Magic Eraser/Fondue/Audio, `Laxfq;`/`Laxhi;` Best Take, `Layqh;` Nixie Audio Magic Eraser, `Laysa;` Unblur/DeepRestore, `Layzt;` Relighting/Unblur/Mochi, `Layyk;` Astro, `Lavsd;` Kepler, `Lavon;` Depth, `Latap;` Cinematic/FaceNeXt, `Lazqu;` AutoFrame, `Lbemw;` Pixel Pro AI range & model checker, `Largg;`, `Lanxc;`, `Lamdy;`, `Larnh;`, `Lseh;`) check `PixelDeviceProvider.getGeneration()` (`ordinal()`, `modernAi` boolean `x`, or `PIXEL_2025` range) and `Build.MODEL`/`Build.DEVICE` inside `Lbemw;`.

**Single-App Hybrid Implementation (`hybrid_4k_ai`, zero hardcoded obfuscated names):**
- `PhotosDeviceProfileEngine.java`: Added `PROFILE_HYBRID_4K_AI` (`SPEC_HYBRID_4K_AI`), keeping `Build.*` and `PackageManager` 100% locked to `Pixel XL / marlin` + `NEXUS_PRELOAD` (suppressing `2017..2099`), while adding wait-free `resolveAiBuildIdentity(slot, original)` (`Pixel 10 Pro XL / mustang`) and `resolveAiPixelGeneration(currentGen)` (cached `Enum.getDeclaringClass().getEnumConstants()` lookup returning `PIXEL_2025`).
- `PhotosSystemAndCoexistPatches.kt`: Structurally discovers `PixelGeneration` enum + its `unlimitedStorage`/`modernAi` boolean fields + `PixelDeviceProvider` interface + Pixel Pro AI checker classes. Applies strict negative Backup/Storage/Quota/Offer exclusion + strict positive AI/Editor/ML allowlist to insert zero-scratch `invoke-static/range` post-hooks (`resolveAiPixelGeneration`) and route `Build.MODEL`/`DEVICE` in Pixel Pro AI classes to `resolveAiDeviceModel/Codename`.
- `PhotosSettings.java` & `PhotosSettingsDialog.java`: Auto-defaults `HIDE_AI_TOOLS` to `false` when built with `hybrid_4k_ai` (and auto-disables `HIDE_AI_TOOLS` when switching to Hybrid in Hub) while keeping the live switch available.

## 2. Verification Results

| Gate | Status | Evidence |
| :--- | :---: | :--- |
| Photos Unit, Sync, Bridge & API 26 (`:extensions:photos:test`, `:patches:test --tests "*Photos*" "*ExtensionBridge*" "*Originality*"`, `:patches:checkAndroidApi`) | **PASS** | `0` API 26 violations; all `PhotosDeviceProfileEngineTest` (incl. `testSingleAppHybrid4kUnlimitedPlusPixel10AiSplitIdentity` + 8-thread concurrency), `PhotosExtensionSyncTest`, `ExtensionBridgeVerificationTest` PASS |
| Provenance, Feature Gap & Aurora Perf CI Gates | **PASS** | `provenance_attribution_gate --strict` (`modified_by=0, errors=0, warnings=0`), `feature_gap_gate --strict` (`blockers=0`), `aurora_performance_gate` PASS |
| Single-App Hybrid APK Build, Sign & Bytecode Audit | **PASS** | `photos-x0r-hybrid-signed.apk` (`71.62 MB`, SHA-256 `3DC1F0D85ECE5071AE1A859F613D7CC2F02B369C7D293230F84CF512DF4C22A0`), `18/18` Morphe `--validate`, `apksigner` v3 PASS, `11/11` `dexdump -c`, **`20` AI gen classes + `2` AI build classes upgraded, `HYBRID_AUDIT_BACKUP_LEAK=0`** |
| Live Device Verification (`49d8c506` Xiaomi 12T Pro, Android 15) | **PASS** | Temporary 2nd clone removed; only `com.google.android.apps.photos.x0r` (`Photos X0R`, `Prism`) installed beside untouched stock `com.google.android.apps.photos`; ART verify `Success`; Cold Start `551 ms`; Account Sheet confirmed **`Không gian lưu trữ không giới hạn`** + `Đã sao lưu xong`; Real Photo Editor opened **`Làm đẹp bằng AI`** cleanly; Live Post-Editor Telemetry: `hybrid_4k_ai (Pixel XL/marlin · 4K Original + Pixel 10 AI) \| build=2016 \| grant=1 \| suppress=19 \| aiGen=29 \| aiBuild=2 \| listFilter=1`, `PID 10479`, **`FATAL_COUNT=0`** |
