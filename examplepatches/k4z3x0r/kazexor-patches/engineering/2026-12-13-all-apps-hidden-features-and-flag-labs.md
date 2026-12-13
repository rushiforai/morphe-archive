# Engineering Checkpoint — All-Apps Hidden Features & Dynamic Flag Labs (2026-12-13)

## Summary
Completed full-portfolio rollout of privacy-guarded **Hidden Features & Dynamic Flag Labs** across all 8 KazeXor apps so every supported application now has live client-side feature flag discovery, curated hidden-feature presets, live override persistence, and structural internal Developer Activity discovery (zero root, zero hardcoded obfuscated names, API 26+ safe).

## Shared Clean-Room Engine (`shared-ui`)
- `shared-ui/src/main/java/app/zaxor/aurora/AuroraFlagLabStore.java`:
  - Isolated per-app override persistence (`x0r_flag_lab_<appId>`).
  - Strict sensitive-key denylist (`token`, `secret`, `password`, `cookie`, `session`, `auth`, `oauth`, `bearer`, `jwt`, `credential`, `private_key`, `apikey`, `csrftoken`, `fb_dtsg`, `c_user`, `datr`, `email`, `phone`, `imei`, `android_id`, `gaid`, `fcm`, `uid`, `sid`, etc.) so secrets and PII are never scanned, displayed, overridden, or logged.
  - Runtime observation (`resolveBoolean`, `resolveLong`, `resolveDouble`, `resolveString`) bounded at 2,048 entries per app + dynamic host `shared_prefs/*.xml` scanner + reversible host preference mirroring (1-tap Reset restores original values).
  - Structural `PackageManager.GET_ACTIVITIES` discovery of real internal/developer/QE/Phenotype/experiment Activities declared in the installed APK.
- `shared-ui/src/main/java/app/zaxor/aurora/AuroraFlagLabDialog.java`:
  - Unified Aurora X0R dark glass Flag Explorer dialog with live search, filter chips (`All`, `Curated`, `Modified`, `Bool`, `Dev`), curated toggle switches, tap-to-override flags, and 1-tap `Rescan` / `Reset All`.
- `shared-ui/src/test/java/app/zaxor/aurora/AuroraFlagLabStoreTest.java`:
  - Unit tests verifying sensitive-key blocking, X0R pref exclusion, bounded observation, curated+observed merging, and value-kind classification.

## Per-App Coverage (All 8 Apps)
| App | Patch / Lab Module | Hub Gating | Default State |
| :--- | :--- | :--- | :--- |
| **Instagram** | `InstagramMobileConfigLabPatch.kt` + `InstagramMobileConfigLab.java` | `isApplied(MOBILECONFIG_DEV_LAB)` (Bento tile + toggle) | Morphe `default = true`, in-app switch `false` |
| **Messenger** | `MessengerMobileConfigLabPatch.kt` + `MessengerMobileConfigLab.java` | `isApplied(MOBILECONFIG_DEV_LAB)` (System row + toggle) | Morphe `default = true`, in-app switch `false` |
| **Google Photos** | `PhotosPhenotypeLabPatch.kt` + `PhotosPhenotypeLab.java` (complements existing 45-flag 8.4.0 Hidden Labs) | `isApplied(PHENOTYPE_FLAG_LAB)` (Quick Studio tile + toggle) | Morphe `default = true`, in-app switch `false` |
| **Google Maps** | `MapsPhenotypeLabPatch.kt` + `MapsPhenotypeLab.java` | `ZaxorMapsPrefs.phenotypeLabPatched()` (System action row) | Morphe `default = true`, live overrides empty/OFF |
| **Spotify** | `SpotifyRemoteConfigLabPatch.kt` + `SpotifyRemoteConfigLab.java` | `isApplied(REMOTE_CONFIG_FLAG_LAB)` (Quick Studio chip + toggle) | Morphe `default = true`, in-app switch `false` |
| **Netflix** | `NetflixExperimentsLabPatch.kt` + `NetflixExperimentsLab.java` (Widevine-L1-safe, complements 382 Hidden Genre Codes) | `isApplied(EXPERIMENTS_FLAG_LAB)` (Feature chip + toggle) | Morphe `default = true`, in-app switch `false` |
| **Zalo** | Upgraded existing `Hidden Zalo Client Features Lab` (40 verified flags) with `ZaloDynamicFlagLab.java` | Existing `ZaloRemoteConfig.hasAnyLabCapabilities()` bitmask | Live opt-in inspector |
| **Locket Widget** | Verified existing `Live Remote Config Flag Explorer` (`LocketRemoteConfigStore` + `LocketRemoteConfigDialog`) | `isApplied(REMOTE_CONFIG_EXPLORER)` | Live opt-in explorer |

## Verification Status
- **All 8 extensions release compile + R8 minify + `.mpe` sync:** `PASS`
- **`:extensions:zalo:testDebugUnitTest` (incl. `AuroraFlagLabStoreTest`):** `PASS`
- **`:patches:checkAndroidApi` (AnimalSniffer API 26):** `PASS`
- **`:patches:test` (158/158 tests, incl. `PatchNameOriginalityTest` 483 patches, `FloatingPillAndSettingsEntryRuleTest`, all 1:1 sync tests):** `PASS`
- **`:patches:generatePatchesList`:** `PASS` (`patches-list.json` regenerated)
- **`scripts/provenance_attribution_gate.py --strict`:** Verified alongside checkpoint.
- **Physical-device runtime testing:** `REAL_DEVICE_TEST_REQUIRED` (not run in this build-only environment).
