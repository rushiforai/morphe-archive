# Google Photos X0R — Upstream Research & Target Analysis

## 1. Official Target APK Verification

- **Package Name:** `com.google.android.apps.photos`
- **Official Stable Version:** `8.3.0.1035852144` (`versionCode: 52801740`)
- **Min SDK:** `24` (`targetSdk: 37`)
- **Distribution:** Universal 4-ABI APK (`arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64`), `213.5 MB`, `9 DEX` files
- **SHA-256:** `581bbebc6f99754a9406ab3f73bf10dba8d0294539ab7300a37f478cd67f7249`
- **Cryptographic Signing Verification (`apksigner verify`):**
  - V3 Signer (`CN=Android, O=Google Inc.`): `5aad2bee6db95d17e05a08d7d1e64c10a1511879154483916b6ae6c7fd9cb0c6`
  - Legacy Lineage Signer (`O=Google, Inc`): `3d7a1223019aa39d9ea0e3436ab7c0896bfb4fb679f4de5fe7c23f326c8f994a` (SHA-1 `24bb24c05e47e0aefa68a58a766179d9b613a600`)

## 2. Upstream Ecosystem Survey (7 Morphe/ReVanced Providers Audited)

| Upstream Provider | License | Observed Patches | Key Findings & Disposition |
| :--- | :--- | :---: | :--- |
| **bearinmindcat/morphe-patches** | GPL-3.0 | 4 | Strong structural hooks for AI/Gemini hiding, DCIM backup/classification, telemetry/Phenotype/GrowthKit stripping, and MicroG-RE routing. **ADOPTED & EXTENDED** with live runtime toggles in `PhotosSettings`. |
| **RookieEnough/De-Vanced** | GPL-3.0 | 4 | Clean `AccountValidityMonitor` + `FrictionlessEligibility` selected-account persistence fix. **ADOPTED & MADE TOGGLEABLE**. |
| **rushiforai/doom-patches** | GPL-3.0 | 7 | AMOLED pure-black dark color token set (`values*/colors.xml`) + viewer tweaks. **ADOPTED** (strictly omitting any Pixel spoofing). |
| **lokesh-sparrow/loki-patches** | GPL-3.0 | 4 | DCIM folder backup control and GmsCore support references. **CROSS-CHECKED**. |
| **hmy0901 / ReVanced** | GPL-3.0 | 3 | Classic ReVanced GmsCore & DCIM references (spoofing patches strictly excluded). **POLICY-FILTERED**. |
| **Akash-Sriram/morphe-google-photos** | No `LICENSE` file | 14 | License file absent — **NO CODE COPIED** (`LICENSE-RESTRICTED`). Audited feature concepts only; excluded all Pixel/Google One unlimited storage spoofing. |
| **KazeXor Original Engineering** | GPL-3.0 | 18 | Aurora X0R v2 Hub (`PhotosSettingsActivity`, bilingual VI/EN, 14 themes, 5 perf modes), lossless ITU-T T.81 JPEG EXIF/GPS Scrubber, Share Link Sanitizer, PBKDF2-100k + `BIOMETRIC_STRONG` AppLock, owned `FLAG_SECURE` Recents Shield, Viewer Brightness Boost, Keep Screen On, 120Hz, OLED Night Dimmer, Double-Back Exit, Symlink-Safe Cache Cleaner, CrashGuard, Side-by-Side Clone (`com.google.android.apps.photos.x0r`), Play Auto-Update Guard. |

## 3. Structural Anchors Verified on `8.3.0.1035852144`

- **Lifecycle & Activities:** `PhotosRoot_Application`, `HomeActivity`, `HostPhotoPagerActivity` (note: Hilt-generated `PhotosRoot_Application.onCreate()` has `<2` local registers, solved cleanly via `PhotosSettings.registerBuildMetadata()` 0-register call anchor).
- **AI / Promo Anchors:** `Server promo but no loaded server promo proto found in graph callback.`, `FeaturePromo{id=`, `Could not get availability of Ask Photos`, `AskPhotosFeatureSettings(isReadyToQueryAskPhotos=`, `LAUNCH_PHOTO_REMIX`, `outfit_try_on`, `image_to_video`, `poptart`, `debug.photos.disable_udon`, `og_bento_storage_card_title`, plus all 7 Create AI tool title strings in `resources.arsc`.
- **DCIM / Local Media Anchors:** `/mars_files/`, `/dcim/`, `Missing required properties:`, ` inCameraFolder`, `ContentResolverWrapper`.
- **Telemetry / Account / Coexistence Anchors:** 3 Phenotype `.binarypb` assets, `LifeboatReceiver`, `InstallReceiver`, `AD_ID`, `EnableTelemetry`, `core_engagement`, `scone-pa.googleapis.com`, `GrowthKit failed to start.`, `ImmediateFuture`, `AccountValidityMonitor`, `CheckAccountTask`, `checkPlayServices`, `ProvideFrctAccountTask`, `Unable to obtain package certificate history.`, and all 16 declared `<provider>` authorities (plus `<queries>` Samsung `SyncStatusContentProvider`).
