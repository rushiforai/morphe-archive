# Bold

`dk.bold`, `COMPATIBILITY_BOLD`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-29 against dk.bold 6.5.2 (versionCode 261, owner-supplied APKCube .apks
bundle merged with APKEditor, arm64-v8a; signer OU=Bold.dk, O=Bold.dk, C=NL, cert SHA-256
4a82f8d0...8d3c). Native Android app, 179k methods; Google Mobile Ads is the only ad SDK (all
eight load entry points present, no AppLovin MAX) and Firebase Analytics/Crashlytics the only
telemetry SDK. There is no Play Billing or RevenueCat class, so the app has no premium tier
and no Enable Premium to write. Disable ads neuters every GMA load with the shared hooks and
leaves MobileAds.initialize alone (rule 9).

## Until 25 December 2026, from inside the entry

2026-12-15: "Disable telemetry" added (written 2026-11-08, unshipped until now): Firebase Analytics
(deactivated manifest read true, AppMeasurementSdk.logEvent returns early), the Crashlytics collection
arbiter answers false and Performance Monitoring is off; FCM and Remote Config untouched. No fingerprints
(class lookups and shared hooks), so no probe; BoldSmokeTest passes; runtime NOT_RUN.

2026-12-20 (6.5.2, no target change): new Hide betting content (the match page odds binder, found by
Match.getOdds + OddsItem.getOdds1 + "binding", sees a null odds list and takes the stock GONE path; no other
odds surface found) and Keep screen on (opt-in: MatchDetailsFragment.onViewCreated sets keepScreenOn on its
view, so it ends with the view). Smoke test, real matcher (new fingerprints OK-unique) and CLI apply without
-f (bundle a9be8723) and a stock-vs-patched comparison pass.
Runtime NOT_RUN: both builds stop at the login onboarding sheet; patched launches without a crash.

## Newer notes
