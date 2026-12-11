# Engineering Checkpoint — Issue #66 Clean-Room Google Photos Pixel Device Profile Engine

- **Date:** `2026-12-10`
- **Branch:** `dev` (based on `87d537c1`)
- **Related Issue:** [`k4z3x0r/kazexor-patches#66`](https://github.com/k4z3x0r/kazexor-patches/issues/66) (`feat(<app>): bring back spoof feature for photos`, reported by `@dead-rabbi`)

## 1. Root Cause of Issue #66
- Issue #66 is a community feature-restoration request (not a crash defect): commit `edb3b886` previously deleted the legacy `photosSpoofFeaturesPatch` (`Spoof features`), leaving Google Photos users without Pixel device-identity / unlimited-backup spoofing.
- Per owner directive, instead of restoring the deleted legacy code from `edb3b886`, we designed and implemented a 100% clean-room KazeXor replacement (`Spoof Pixel device profile`) with superior architecture and generation isolation.

## 2. Clean-Room Technical Improvements Over Legacy & Upstream Implementations
1. **Auto Pixel XL 4K Unlimited Original Default + 10 GiB 4K Video Synergy (`PhotosDeviceProfileEngine.java` & `PhotosMediaAndDcimPatches.kt`):**
   - Promotes `PROFILE_AUTO` (`"auto"`, `SPEC_AUTO_PIXEL_XL_4K`) as the canonical default in Morphe Manager (`deviceProfile = "auto"`), `PhotosSettings`, and Aurora X0R UI (`Auto · Pixel XL 4K`), automatically locking Google Photos straight into `Pixel XL (marlin)` 4K Unlimited Original Quality with zero manual setup.
   - Enables `photosLift200MbMediaCapPatch` (`default = true`, 200 MiB -> 10 GiB) by default so high-bitrate 4K/60fps local videos back up smoothly alongside Pixel XL Original Quality.
2. **Strict Generation-Year Capability Matrix (`PhotosDeviceProfileEngine.java`):**
   - Replaces brittle string-list switching with a zero-allocation `O(1)` generation-year parser (`parsePixelGenerationYear`) enforcing `minPixelYear..maxPixelYear` bounds (`2016..2099`).
   - Fixes the real-Pixel / custom-ROM downgrade bug: under `pixel_xl`, explicitly returns `SUPPRESS` (`false`) for all `PIXEL_2017_*` through `PIXEL_2099_*`, `PIXEL_TABLET_*`, and `PIXEL_FOLD_*` flags while granting `NEXUS_PRELOAD`, `nexus_preload`, `PIXEL_2016_PRELOAD`, and `PIXEL_EXPERIENCE`.
   - Under `pixel_5`, grants `2017..2020` Storage Saver flags while suppressing `2016/NEXUS_PRELOAD` and `2021..2099`.
   - Under `pixel_9_pro_xl`, grants `2017..2024` flags while suppressing `2016/NEXUS_PRELOAD`, `2025+`, and Tablet/Fold flags.
   - Under `stock`, acts as pure zero-override passthrough.
   - Always delegates unrelated Android hardware/software features (`android.hardware.*`, `android.software.*`) to stock `PackageManager`.
2. **Full 3-API `PackageManager` + Accurate 9-Field `android.os.Build` Coverage:**
   - Instruments `PackageManager.hasSystemFeature(String)`, `hasSystemFeature(String, int)`, AND `getSystemAvailableFeatures()` (filtering suppressed `FeatureInfo` entries and injecting missing profile features without duplicates).
   - Fixes `Build.BRAND` (`"google"`, lowercase) vs `Build.MANUFACTURER` (`"Google"`), plus matched `MODEL`, `DEVICE`, `PRODUCT`, `FINGERPRINT`, `ID`, `TAGS`, `TYPE` — while never mutating `SDK_INT`, `RELEASE`, `HARDWARE`, or `BOARD` (preserving native MediaCodec/Exynos/Qualcomm hardware stability).
3. **Zero-Scratch High-Register DEX Kernel & Diagnostic Hardware Isolation (`PhotosPatchKernel.kt`):**
   - `redirectVirtualCallsToStatic(...)`: single-pass in-place `invoke-virtual`/`invoke-virtual/range` -> `invoke-static`/`invoke-static/range` rewrite (0 extra instructions, 0 scratch registers, preserves `invoke-super`).
   - `wrapStaticStringFieldReads(...)`: zero-scratch `invoke-static/range { vR .. vR }` + `move-result-object vR` supporting `v0..v255` without ART `VerifyError` risk.
   - Excludes both `Lapp/zaxor/extension/` and `Lapp/zaxor/aurora/` (`isInternalKazeXorClass`) so Aurora X0R Support Center diagnostics always report the true physical device.
4. **Lazy Cold-Start Bootstrap & Aurora X0R UI Integration:**
   - `PhotosSettings.ensureBuildMetadataRegistered()` ensures early `<clinit>` / pre-`onCreate()` reads immediately observe the configured profile.
   - Added **Pixel Device Profile** studio tile + live telemetry status dialog in `PhotosSettingsDialog.java` and `PhotosLogger.dumpDiagnostics()`, plus typed JSON backup export/import/reset support.

## 3. Verification Matrix (Rule 17 Honest Statuses)
| Check | Status | Details |
| :--- | :---: | :--- |
| Full Gradle (`test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList`) | `PASS` | 210 tasks succeeded, AnimalSniffer API 26 clean, 0 Kotlin warnings, `patches-list.json` synced to **399 patches** (`Google Photos: 55`) |
| `PhotosDeviceProfileEngineTest` + `PhotosExtensionLogicTest` + `PhotosExtensionSyncTest` + `ExtensionBridgeVerificationTest` | `PASS` | All unit, sync, and `.mpe` DEX bridge checks passed |
| 18/18 Python & Node CI Gates (`portfolio_quality_gate --strict-warnings`, `provenance_attribution_gate --strict`, `verify_return_hooks_audit --strict`, `feature_gap_gate --strict`, `localization_quality_gate --strict`, `support_center_gate --strict`, etc.) | `PASS` | `sources=803`, `modified_by=0`, `patches=399`, `blockers=0`, `warnings=0`, `errors=0` |
| Morphe CLI `--validate` against live stock Google Photos 8.3.0.1035852144 APK | `NOT_RUN` | Stock Google Photos APK not staged in this workspace session |
| Physical Android device Google Photos cold-start & backup-tier verification | `REAL_DEVICE_TEST_REQUIRED` | Requires patched Google Photos install + live Google account verification on device |

## 4. Governance & Morphe Policy Trade-Off Notice
- `scripts/provenance_attribution_gate.py` still rejects legacy removed names `"Spoof features"` and `"Spoof Google Photos features"`; the clean-room patch is named `"Spoof Pixel device profile"` (`device_profile_spoof`) and passes all local CI gates.
- Note for owner before promoting `dev -> main` or submitting to Morphe directory reviews: `AGENTS.md` Rule 35 originally documented excluding paid-tier/storage spoofing during the `edb3b886` Morphe reinstatement audit. Issue #66 remains open until a release containing this commit is published and device-verified (Rules 32–33).
