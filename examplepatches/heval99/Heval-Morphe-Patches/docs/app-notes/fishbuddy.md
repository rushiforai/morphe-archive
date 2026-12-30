# FishBuddy

`no.fishbuddy_playground.app`, `COMPATIBILITY_FISHBUDDY`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-08-20 against FishBuddy v11.0.84 (Android 7.0+, split bundle).
Premium gate is User.hasPremium()Z (no.fishbuddy.app.data.models.User),
reads the server-populated `roles` HashMap for the "premium" entitlement.
Subscription managed via RevenueCat (no ad SDKs). Class + method names
un-obfuscated.

Re-verified 2026-09-17 on 11.0.101 with morphe-cli -f: Enable Premium still applies.

Verified 2026-10-07 against 11.0.125 (versionCode 110125, APKPure): Enable Premium
applies unchanged; FishBuddySmokeTest passes.

2026-10-12 APK-finder audit: only distributed as a split bundle (APKMirror BUNDLE /
APKPure-Uptodown XAPK), so apkFileType is APKM.

2026-10-19: older target 11.0.101 dropped (latest version only, owner); FishBuddySmokeTest
runs against 11.0.125.

2026-10-25: updated to version 11.0.137 (versionCode 110137; APKPure XAPK merged, same
signer); FishBuddySmokeTest passes on patcher 2.0.0; anchors unchanged.

2026-11-25: updated to version 11.0.153 (versionCode 110153; Google Play via gplaydl, arm64-v8a,
same signer). User.hasPremium() bytecode is identical to 11.0.137 (roles HashMap "premium" read).
The app ships as a split bundle (APKM), not a universal APK.

2026-11-28: updated to 11.0.156 (110156), Play, same signer; anchors unchanged (FingerprintProbe OK-unique), smoke-tested and CLI without -f; runtime NOT_RUN.

2026-12-03: updated to 11.0.158 (110158), Play, same signer; User.hasPremium()Z identical to 11.0.156 (dexindex similarity 1.0,
class and method names are not obfuscated). OK-unique on the real matcher; smoke test and CLI without -f verified (one changed method); runtime not run. The only com.google.android.gms.ads code
is the advertising-ID client the Firebase SDKs use; no ad-serving SDK (no MobileAds, no ca-app-pub id) was found.

2026-12-03: Disable telemetry added (anchors on 11.0.158): LogRocket session replay (com.logrocket.core, kept package; the init is the
one static void calling LogRocketCore.<init>, which FishBuddyApplication.attachBaseContext reaches through the SDK start helper only
when the user has not opted out, so a skipped init is a state the app handles); Firebase Analytics/ad ID, Crashlytics and Sessions
through the shared manifest-switch helper (Performance is not bundled; Messaging, Installations, Remote Config, Auth, Firestore
and App Check untouched); Mapbox Maps' Java telemetry (MapTelemetryImpl senders; the native Mapbox layer is not covered).
Left alone: Adjust (com.adjust.sdk is bundled but Adjust.initSdk and every AdjustConfig constructor have no callers in the app, so it
never starts; the app only calls enable/endFirstSessionDelay/getAdid after consent, which stay queued without init) and RevenueCat
(entitlement and billing, Enable Premium relies on User.hasPremium). Runtime not run.
Disable telemetry also stops LogRocket's startup provider (com.logrocket.core.ApplicationInitProvider.onCreate()Z returns true
at once: no uncaught-exception wrapper, no upload of leftover crash files; nothing depends on it while the core never initialises).

Verified 2026-12-03 on 11.0.158: fresh smoke test, CLI without -f accepted, whole-APK diff equals the expected set (13 methods
plus the provider onCreate); the native Mapbox layer is not covered. Runtime NOT_RUN.

## Newer notes
