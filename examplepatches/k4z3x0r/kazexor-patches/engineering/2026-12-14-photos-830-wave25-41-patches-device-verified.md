# Engineering Checkpoint — Google Photos 8.3.0.1035852144 Wave 25 Full Ecosystem Apex (44 Patches / 51 Live Features)

- **Date:** 2026-12-14
- **Branch:** `dev`
- **Target Baseline:** `com.google.android.apps.photos` **`8.3.0.1035852144`** (`versionCode=52801743` `arm64-v8a` / `52801725` `universal`, `minSdk=24`, `targetSdk=37`)
- **Removed Beta Target:** `8.4.0.1038368332` (`52841751` / `52841733`) purged from `PhotosConstants.kt`, `patches-list.json`, `README.md`, `PATCHES.md`, `PhotosSettingsDialog.java`, and local `apks/`.
- **Verified Stock APK:** `apks/com.google.android.apps.photos_8.3.0.1035852144-52801743_minAPI24(arm64-v8a)(nodpi)_apkmirror.com.apk`
  - **SHA-256:** `97285326CDE0A5D2D398F128E38603F6BB23B161AFB01C74277F8B113CD6B253` (`186,522,226` bytes)
  - **Signature:** `apksigner verify` `RC=0` (`5aad2bee...` Google Inc. v3.1 + `3d7a1223...` Google, Inc v2/v3) & REA `inspect_apk_signature` (`ev_7ee37549...`)
  - **REA Package Audit:** `inspect_android_package` (`ev_dbfdd7ed...`) — `71,316` classes, `7,803` resources, `466` components; `11/11` native `.so` libraries 16 KB ELF aligned (`100%`).

## Wave 25 Clean-Room Additions (7 New Modular Patches -> 44 Total, 51 Live Features)

Audited across Morphe (10 repos), LSPosed/Xposed (`Pixelify-GPhotos`, `XposedGPhotos`), iOS, and Desktop (`GPTK`) ecosystems. All 7 new patches are **100% original KazeXor clean-room implementations** (`modified_by=0`, `0` hardcoded R8 descriptors, `0` `X0R` prefixes in patch names, `0` external name collisions, Smart Recommended Defaults `default = true` / in-app switch `false`, strict `isApplied(...)` Hub gating):

1. **`Restore Creations & Made-for-You archive`** (`RESTORE_MADE_FOR_YOU_CREATIONS`) — 9 verified `8.3.0` Made-for-You & Creations `BooleanSupplier` flags + `PhotosCreationsArchiveEngine` offline Creations scanner & scoped `MediaStore` exporter (`Pictures/PhotosAurora-Creations`).
2. **`Proactive on-device AI & MDD prefetcher`** (`PROACTIVE_AI_MODEL_PREFETCH`) — 12 eager AI/MDD model prefetch flags + 2 delay/pruning suppressors + 1-tap `PhotosRuntime.triggerPhenotypeAndMddSyncNow(...)` in `PhotosAiModelGuardian`.
3. **`Floating pill dock & Story typography`** (`FLOATING_DOCK_STORY_TYPOGRAPHY`) — 6 Story font & Memories carousel flags + REA-verified native hooks on `FloatingTabBarLayout.onLayout(ZIIII)V` (`ev_fd75bfbf...`) and `StoryViewActivity.onStart()V` (`ev_0eeff4ea...`).
4. **`External SD & USB OTG gallery bridge`** (`EXTERNAL_USB_OTG_BRIDGE`) — Register-aliasing-safe `(Z)Z` hook on `StorageVolume.isRemovable()Z` paired with zero-root 2-phase SAF `PhotosExternalVolumeBridge`.
5. **`Pro AI video boost, stabilization & relighting`** (`PRO_VIDEO_BOOST_RELIGHTING`) — 11 verified `8.3.0` Pro editor flags (`enable_snapper_video_boost`, `enable_hdrnet_spotlight`, `enable_spotlight_kalman_smoothing`, `enable_epi_resolution_for_relighting_effect`, `enable_sky_decrypt_native`, `fondue_skip_face_count_check`, etc.).
6. **`Local face clustering & private album filters`** (`LOCAL_FACE_CLUSTERING_FILTERS`) — 7 verified `8.3.0` on-device face clustering & album filter flags (`local_face_cluster`, `enable_private_album_face_filtering`, `enable_shared_album_face_filtering`, `face_ssd_v5`, etc.).
7. **`RAW retention & Locked Folder readiness`** (`RAW_RETENTION_LOCKED_FOLDER_GUARD`) — 4 retention/readiness enable flags (`blanford_retain_rawish`, `force_mars_ready`, `mars_force_on`, `memory_slideshow_settings`) + 3 destructive-cleanup suppressors (`blanford_delete_rawish_post_upload`, `skip_raw_images`, `trash_time_reduction_for_non_default_gallery_devices`).

## Morphe Admin Compliance & Community Acknowledgements
Updated respectful Community Acknowledgements thanking the **Morphe Admins & Maintainers** and inspiring Google Photos community authors in both `README.md` and `docs/UPSTREAM.md`.

## Verification Evidence

| Check | Status | Evidence |
| :--- | :--- | :--- |
| `:extensions:photos:test` | **PASS** | `107/107` JUnit tests (`PhotosWave25EcosystemApexTest` + `PhotosExtensionLogicTest` + `PhotosWave24SovereignTest`) |
| `:patches:test` (`PhotosExtensionSyncTest`, `PatchNameOriginalityTest`) | **PASS** | `44` Photos patches / `51` features 1:1 sync (zero `X0R` prefixes); `617` total portfolio patches, `0` collisions, `0` raw reflection |
| `:patches:checkAndroidApi` (`AnimalSniffer` API 26) | **PASS** | `0` API 26 violations |
| `provenance_attribution_gate.py --strict` + 3 CI gates | **PASS** | `4/4 PASS` (`sources=1255`, `modified_by=0`, `patches=617`, `errors=0`, `warnings=0`) |
| Morphe CLI `--validate` (ALL `44/44` patches + Clone) | **PASS** | `44/44` applied, `0` failed, `SEVERE=0`, `53.6s`, `552` classes mutated |
| `apksigner verify` | **PASS** | `RC=0` |
| Physical Device Live QA (`49d8c506`, Xiaomi 12T Pro `22081212G`, Android 15 SDK 35, `arm64-v8a`, rooted `/system/bin/su`) | **PASS** | `pm install -r -d` `Success` -> `ART verify` `Success` -> `HomeActivity` live (`PID=23959`) -> `PhotosSettingsActivity` rendered `v1.137.0-dev.16 • 8.3.0 • 120Hz`, `30 / 51 tính năng đang bật`, `safeMode=false`, `FINAL_FATALS_COUNT=0` with all 7 Wave 25 features actively enabled. *(Tested on rooted device; non-root parity preserved via zero-root extension design).* |
