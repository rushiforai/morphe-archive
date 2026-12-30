# Blockbuster

`dk.tdc.blockbuster.nordic`, `COMPATIBILITY_BLOCKBUSTER`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-11-08 against dk.tdc.blockbuster.nordic 7.1.27 (versionCode 610000900, Google
Play arm64-v8a split set merged with APKEditor; signer O=Visualized, cert SHA-256
a0b7ba54...a4e7). React Native (SF Anytime player modules bundled).
  - Disable telemetry: @react-native-firebase/analytics (the JS consent flow can re-enable
    collection, so the native module's setAnalyticsCollectionEnabled argument is pinned to
    Boolean.FALSE) plus the Sentry RN SDK, whose every SentryAndroid.init overload returns at
    once. Firebase auto-init of Sentry is already off in the stock manifest. Firebase
    Messaging, the Play Billing purchase flow and the player are untouched.
  - No ads: the only play-services-ads classes are the advertising-ID client; rentals and
    subscriptions are Play Billing + SF Anytime account state, so no client-side premium gate.
Smoke-tested; not run on a device.

## Until 25 December 2026, from inside the entry

2026-12-17: updated to version 7.1.29 (versionCode 639954290, same O=Visualized signer). 7.1.29 ships no Sentry SDK (no io.sentry
classes, native libraries or JS bundle references), so Disable telemetry dropped its SentryAndroid.init step; the smoke test now asserts
Sentry is absent. BlockbusterSmokeTest PASS, FingerprintProbe 1/1 OK-unique, CLI 2.7.0 without -f applied Disable telemetry; full
comparison: 1 method changed (setAnalyticsCollectionEnabled forced false), manifest gains the Firebase switches, aapt2 resource dump
unchanged. Runtime NOT_RUN.

## Newer notes
