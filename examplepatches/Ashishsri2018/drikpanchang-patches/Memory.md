# Memory

Running log of session changes and achievements. Keep concise; newest entries on top.

## 2026-12-22 (v1.0.2 fix)

- v1.0.1 patched app still crashed on launch on device. With the startup VM running stock again, the remaining blocker is the PairIP startup program/native integrity enforcement.
- v1.0.2 re-blocks `StartupLauncher.launch` and adds `verifySignatureMatches`→true plus `LicenseClient.initializeLicenseCheck`/`stopTrial` and `TrialClient.stopTrial` blocks. Ads/telemetry unchanged from v1.0.1.
- Re-verified smoke test: all=9, ads=3, telemetry=2, pairip=4 changed classes, all `exception=null`. If still crashing, isolate by applying without `Remove telemetry`.

## 2026-12-22 (v1.0.1 fix)

- v1.0.0 patched app crashed on launch on device. Likely cause: `APPLICATION_ID` metadata removal — UMP core (`z83`) throws when missing and `g8.c()` reads it; consent init runs in every `DpActivity.onCreate`.
- v1.0.1 reverts the risky parts to stock behavior: `APPLICATION_ID` kept, UMP gate (`yd5.a`) no longer forced false, `StartupLauncher.launch` no longer patched (VM asset strings-audited: no signature/license refs). Ads/telemetry still removed via the remaining fingerprints.
- Re-verified smoke test: all=7, ads=3, telemetry=2, pairip=2 changed classes; `APPLICATION_ID` present in patched manifest.

## 2026-12-22

- Scaffolded `drikpanchang-patches` from `quickedit-patches` for Hindu Calendar - Drik Panchang 2.6.7 (`com.drikp.core`, `versionCode 1419267`, XAPK, minSdk 32).
- Reverse-engineered the APKPure XAPK (base `3030c19a15e928f1bf7b5498d4ce0ed5`): unobfuscated app classes, GMA Next-Gen ads (`ads_mobile_sdk`), UMP via `yd5`, Firebase (Crashlytics `hg1`, Analytics stripped of `logEvent`), PairIP protection.
- `Remove ads`: consent gate (`yd5.a`), SDK-init spawner (`DpActivity.E`), banner/native loaders + `xp5.c/d/f`, core native loaders (`p51.d/e`); manifest permission/metadata/`AdActivity` edits.
- `Remove telemetry`: Crashlytics `hg1.b/c` + Analytics `setCurrentScreen` no-ops; install-referrer removed; AppMeasurement/Sessions/data-transport components disabled. `FirebaseInitProvider` kept so FCM keeps working (unlike QuickEdit).
- `Disable PairIP checks`: `SignatureCheck.verifyIntegrity`, `LicenseClient.checkLicense`, `StartupLauncher.launch` — required for the re-signed patched app to start.
- Built `patches-1.0.0.mpp`; smoke-tested with `validate = true` against the base APK: all patches `exception=null`; changed classes all=9, ads=4, telemetry=2, pairip=3 of 9275. Manifest verified (ads/telemetry permissions+metadata gone, 8 components disabled, FirebaseInitProvider/FCM untouched); patched methods spot-checked in jadx.
