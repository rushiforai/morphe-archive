# Weather Underground

`com.wunderground.android.weather`, `COMPATIBILITY_WUNDERGROUND`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-09-17 against com.wunderground.android.weather 6.20.1
(versionCode 2019070035) from APKPure. The ad-free purchase is evaluated locally by the
Adobe Airlock SDK ("ads.Ad Free" entitlement); the getters in AirlockValueUtil,
PremiumHelper and WUApplication are unobfuscated. FeatureManager.initAdManagers() reads the
raw Airlock feature and starts the ad SDKs, so it is also neutered (2026-10-10, issue #45:
ads came back after a few launches when only the getters were forced).

2026-12-15: Disable telemetry added on the same 6.20.1 APK (SHA-256 28a5f9ae..., signer
unchanged; WeatherUndergroundSmokeTest, FingerprintProbe 18/18, CLI without -f and full
comparison (18 changed methods = targets)): Firebase Analytics, Crashlytics
and Sessions switches (shared helper); both AppsFlyer wrappers' startTracking/trackEvent
return early; the mParticle service's suspend entry points (start, started, logEvent,
login, register, logout, reset, setDeviceLocation, setUserAttributes) return Unit, so
the app never starts mParticle (its only app reader of MParticle.getInstance() is null-checked;
mParticle marketing push is no longer registered);
BeaconKit StandardBeaconService.sendBeacons returns an empty BeaconResults. Anchors are the
unobfuscated wrapper/library class and method names. Airlock, the privacy kit, weather alert
push (push_library) and Remove ads are untouched. Runtime NOT_RUN.

## Until 25 December 2026, from inside the entry

2026-12-20 (6.20.1, no target change): new Disable rating prompts (SmartRatingsDialog.showInitialDialog, the
only entry to the smart-ratings dialogs, returns at once; the launch counter stays stock). Smoke test, real matcher
(new fingerprints OK-unique), CLI apply without -f and a stock-vs-patched comparison pass. Emulator: two cold
launches without a crash; first-run screen only, so the pop-ups were not reached.

2026-12-23: opt-in "Hide news card" (card 8 is not added to the home page list). Read in the 6.20.1 dex; smoke test, real matcher
and CLI apply pass; runtime NOT_RUN.

2026-12-24: opt-in "Hide home cards" (six cards, same list as "Hide news card"). updateCardsList now takes the smart
forecast out by its number instead of by position 6, which is another card once an earlier one is hidden.

## Newer notes
