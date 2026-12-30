# Viaplay

`com.viaplay.android`, `COMPATIBILITY_VIAPLAY`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-29 against com.viaplay.android 26.42.1 (versionCode 2642010, user-supplied
APKCube .apks merged with APKEditor, arm64-v8a only; signer CN=Niklas BJorkholm, OU=MTG,
cert SHA-256 8b1a306b...aa2c). The app and most of Firebase are R8-obfuscated into rotating
top-level classes, so the anchors are stable strings, kept library classes (com.npaw.*,
com.nielsen.*, androidx.media3.*), the kept com.viaplay.tracking model classes and method
shape (fingerprints in viaplay/misc/telemetry and viaplay/ads).
  - Disable telemetry: the Crashlytics data-collection gate (the ()Z method logging
    "Crashlytics automatic data collection ") and Firebase Performance's monitoring check
    ("fpr_enabled" + "com.google.firebase.perf.SdkEnabled") answer false; the shared
    forceAnalyticsDeactivated() makes the "firebase_analytics_collection_deactivated" read
    answer true (the manifest does not set it); the NPAW initializer ("Viaplay Android
    Mobile", the only NpawPluginProvider.initialize caller) and the Nielsen wrapper ("Failed
    to initialize Nielsen SDK", the only AppSdk constructor call) return at entry, and every
    reader null-checks NpawPluginProvider.getInstance() / the AppSdk field; the static
    Cronos dispatcher (VPTrackingEvent, BaseData, List)V returns at entry, so no
    cronos-events.viaplay.com session or event is sent (its callers ignore the result).
    The CSE playback/ad beacons, OneTrust and continue watching are untouched.
ViaplaySmokeTest asserts every step; the CLI (no -f) applies it. Runtime 2026-10-29
(emulator, dev.3 bundle, stock control): the patched cold start reaches the login screen
through the permission and consent dialogs with no crash, and Firebase Analytics logs "App
measurement deactivated via the manifest" where stock initializes it. Sign-in and VOD
playback need a subscription and have not been seen.

## Until 25 December 2026, from inside the entry

2026-11-13: updated to version 26.45.0 (versionCode 2645000; APKPure bundle merged,
arm64-v8a; signer CN=Niklas BJorkholm OU=MTG, cert SHA-256 8b1a306b...2aa2c, matches).
All six Disable telemetry steps (Crashlytics gate, Firebase Performance check, Firebase
Analytics manifest flag, NPAW and Nielsen initializers, Cronos dispatcher) match
uniquely; ViaplaySmokeTest passes. 26.44.0 dropped (latest verified version only).

2026-11-25: updated to version 26.46.0 (versionCode 2646000; Google Play, arm64-v8a, same
signer); no patch code changed (no separate old-vs-new anchor diff was run: the smoke test and a CLI run without -f matched every anchor). 26.45.0 dropped.

2026-11-27: updated to version 26.47.0 (versionCode 2647000), no patch code changed. Smoke test passed; CLI without -f applied every patch. Runtime not run. 26.46.0 dropped.

2026-12-11: updated to 26.49.0 (2649000, Play arm64-v8a, same signer; Play moved past the
sweep's 26.48.0). ViaplaySmokeTest 1/0; CLI 2/2 (output
1140872105D85B69CC983EE282B9D8F40299939BDDB6F2F5A7DEAB4B7C9B8699); independent verification
PASS (byte-identical output); rc=0 without -f. The NPAW initializer moved to gfb.a(ViaplayApplication); it is re-anchored on the
AnalyticsOptions.setAppName + NpawPluginProvider calls (the app-name string is in d9k). Runtime NOT_RUN.

2026-12-19: updated to version 26.50.0 (versionCode 2650000, Play, same signer), no patch code changed.
Smoke test and FingerprintProbe pass; CLI without -f applied every default patch. 26.49.0 dropped. Runtime NOT_RUN.

2026-12-20 (26.50.0, no target change): new Allow free rotation (opt-in): phones get the tablet value -1
instead of sensorLandscape 6 in VPPlayerActivity.onCreate and the player's TVE cell fragment onCreate
("bundle.pop.fragment"), the only two setRequestedOrientation(6) callers; the activity handles orientation
changes itself (configChanges), so it is not recreated. Smoke test, real matcher (new fingerprints OK-unique)
and CLI apply without -f (bundle a9be8723) and a stock-vs-patched comparison pass.
Emulator: launches without a crash; the player NOT_RUN (needs a subscription).

2026-12-23: "Disable rating prompts" (the Play review request). Read in the 26.50.0 dex; smoke test, real matcher
and CLI apply pass; runtime NOT_RUN.

## Newer notes
