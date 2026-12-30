# Allente

`com.canaldigital.go`, `COMPATIBILITY_ALLENTE`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-11-08 against com.canaldigital.go 6.2.1.0 (versionCode 1000006031, Google Play
arm64-v8a split set merged with APKEditor; signer CN=Kristian Hesthaug, O=Canal Digital AS,
cert SHA-256 2497860f...0d39d). React Native TV app.
  - Disable telemetry: @react-native-firebase/analytics, shipped enabled by the stock
    manifest. The native module's setAnalyticsCollectionEnabled argument is pinned to
    Boolean.FALSE and the Firebase switches are set. Firebase Messaging (push) is untouched.
  - No ads and no billing client: the subscription is an Allente account state. The bundled
    Play Integrity API is only used by the Firebase Auth phone sign-in flow
    (s7.b.a(FirebaseAuth, ...)), not as an anti-tamper check on the app signature.
Smoke-tested; not run on a device.

## Until 25 December 2026, from inside the entry

2026-11-28: updated to 6.3.0.0 (1000006076), Play arm64-v8a split set as before, same signer; anchors unchanged (FingerprintProbe OK-unique), smoke-tested and CLI without -f; runtime NOT_RUN.

2026-12-15: "Disable telemetry" extended on the same 6.3.0.0 APK: New Relic (with session replay) is
started only from JS through the RN bridge Lcom/NewRelic/NRMModularAgentModule;->startAgent (kept
library name; its impl is the only NewRelic.start caller), which now returns at once; the bridge's
other methods call New Relic's static API, which was checked to tolerate an agent that never started.
ReactNativeFirebasePerfModule.setPerformanceCollectionEnabled is pinned to FALSE like the analytics
switch. AllenteSmokeTest, FingerprintProbe (3 OK-unique), CLI without -f and the full stock-vs-patched comparison (3 methods changed, resources unchanged; the manifest delta is the existing telemetry manifest patch) verified; runtime NOT_RUN.

## Newer notes
