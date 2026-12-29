# Verification coverage

> **Historical baseline (2026-11):** the original-container table below was recorded with
> the unified patcher 2.8.1 bundle and Morphe Desktop 2.6.3 using `--validate`. Current
> audited toolchain is patcher 2.9.0 / Manager floor 2.11.0 / desktop CLI 2.7.0; see
> `docs/AUDIT-2026-12-19.md` and `docs/BUILDING.md` for the current test, synthetic-apply
> and bundle-verification gate. Keep the historical rows as provenance, not as fresh
> verification claims for later builds.

Verified with the unified patcher 2.8.1 bundle and Morphe Desktop 2.6.3 using `--validate`. App packages are private fixtures and are not included in this repository.

## Passed original-container patch runs

| Target | Coverage |
|---|---|
| Pdb 2.135.1 | Full XAPK; install and launch to `LoginActivity` on a clean emulator, no fatal logcat errors (historical; superseded by the 2.145.0 from-scratch rebuild below) |
| MyDialog 18.7.0 | Full APKS; patch run passed. Native code is arm64-v8a only, so no x86_64 launch is claimed |
| Glassdoor 13.16.0 | Full APKS |
| Jooble 1.49.0 | Full APKS |
| Runna 8.63.0 | Full APKS |
| Pluralsight 2026.11.05 | Full APKS |
| Skillshare 5.4.81 | Full APK containing all four declared ABIs |
| We Love Deals 1.2.0 | Full APKS; required arm64 native snapshot was present |
| Nike Run Club 4.80.1 | Full APK; native access-gate patch was required and applied |
| Material Capsule 17.3 | XAPK reconstructed from the original base and original split files |
| Strava 486.9 | Full XAPK with arm64-v8a and armeabi-v7a |
| Strava 486.11 | Full XAPK with arm64-v8a and armeabi-v7a |
| Strava 490.15 | Full APKS; install and launch to `WelcomeCarouselActivity` on a clean emulator, no fatal logcat errors |

Optional cross-DEX SDK verification reported missing third-party classes already absent from the original apps' DEX sets. Those diagnostics are not treated as patch failures; the required fingerprint validation and rebuilds passed.

## Current Pdb 2.145.0 rebuild verification

* Static: Morphe Desktop `patch --unsigned --validate` on the 2.145.0 base APK applied **12/12 default patches**, `failedPatches: []`; manifest/layout/DEX checks recorded in `docs/pdb.md`.
* Emulator: Android 16/API 36 x86_64 with native bridge, signed patched base + re-signed original `split_config.arm64_v8a` (emulator-only workaround because Pdb's MMKV assets are ARM), launch reached `LoginActivity` with no FATAL/ANR; `morphe_settings` shortcut published; long-press shortcut opened `PdbSettingsActivity` with rows rendered and no crash. Not verified: signed-in flows, IAP, push, authenticated API calls.

## Old-versus-new checks

Pdb, MyDialog, Runna, Nike, and Strava 490.15 were also patched with the pre-migration bundle. Applied patch sets are unchanged except for the intentional removal of the independently selectable `Pdb Extras — resources` and `Extra settings resources` entries. Their functionality is now executed by the unified named patches. All five decoded `AndroidManifest.xml` comparisons are identical.

## Not verified

No suitable original input was available for Hutch 4.4.1, Shima+ 0.5.1, Glassdoor 13.15.1, Jooble 1.47.0, MyDialog 18.6.5, or Nike Run Club 4.80.0. A file initially mislabeled as a Shima base APK was independently identified as Fitbit and was not counted as a Shima verification result. These targets are not marked as verified here.

Launch tests cover installation and reaching the app's initial screen only. They do not claim authenticated flows, purchases, messaging, playback, or server-side entitlements. MyDialog's original APKS contains arm64-v8a native code only, and its compatibility declaration is restricted accordingly.
