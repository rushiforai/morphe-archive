# Pocket Color Wheel

`com.pocketcolorwheel.PCW`, `COMPATIBILITY_PCW`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-09-27 against com.pocketcolorwheel.PCW 3.26 (versionCode 57,
user-supplied APKPure APK). The free app has no premium gate: no billing client,
no license checks and no references to the separate Pro package - it monetizes
purely through Google Mobile Ads initialized from `ApplicationClass.onCreate`.
The "Disable ads" patch hooks that stable library surface (initialize, every
load/loadAd and the app-open preloader). The Pro app
(com.pocketcolorwheelpro.pro) is a standalone paid listing that mirrors do not
serve, so there is nothing to verify against it.

2026-10-12 APK-finder audit: only distributed as a split bundle (APKMirror BUNDLE /
APKPure-Uptodown XAPK), so apkFileType is APKM; any "universal APK" note below is outdated.

2026-10-14: Disable ads also neutralises the other MobileAds statics (rule 9).

2026-12-03: updated to version 3.27 (versionCode 58, Play split set merged; signer is Play app signing, same
cert hash as before). Disable ads has no Fingerprint objects: every GMA library class and method it hooks is
unchanged by dexindex diff, and the smoke test passed on 3.27. No new ad, telemetry or billing SDK; Firebase,
Google Analytics and UMP were already there; UMP consent is left alone. Runtime not run.

2026-12-03: added Disable telemetry (Firebase Analytics + ad id via forceFirebaseManifestSwitches, keyed on the SDK's
manifest-flag strings, so R8 renames don't matter): 1 deactivated reader and 2 ad-id readers forced. The only telemetry SDK:
no Crashlytics, Sessions, Performance, Sentry, AppsFlyer, Facebook, Adjust etc. strings; the helper fails the patch if
Crashlytics, Sessions or Performance appears (requireAbsent guards only those). Smoke test (fresh) and CLI without -f
verified; whole-APK method diff: 31 changed methods (28 ads, 3 telemetry), all intended; runtime not run.

## Newer notes
