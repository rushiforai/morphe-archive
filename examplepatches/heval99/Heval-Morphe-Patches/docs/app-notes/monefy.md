# Monefy

`com.monefy.app.lite`, `COMPATIBILITY_MONEFY`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-09-17 against com.monefy.app.lite 1.22.11 (versionCode 2229) from APKPure.
The app code is R8-obfuscated but the entitlement helpers are readable:
the master pro check (pro-app package id or cached IAP flag), the cached IAP flag the
RevenueCat callback writes, and the subscription-expired state. The 2026-09-17 patch
pinned their R8 names (gh.o / GeneralSettingsProvider.F / zt.p).

2026-10-12 APK-finder audit: only distributed as a split bundle (APKMirror BUNDLE /
APKPure-Uptodown XAPK), so apkFileType is APKM; any "universal APK" note below is outdated.

Re-anchored 2026-10-19 on 1.22.11 (MonefySmokeTest + CLI disassembly): no R8 names. The
master pro check is the public static ()Z on the Application class (ClearCashApplication,
R8-renamed gh) holding "com.monefy.app.pro"; GeneralSettingsProvider's ()Z holding
"KEY_GOOGLE_PLAY_MONEFY_PRO_IN_APP_BOUGHT" is forced true; the ()Z holding
"KEY_MONEFY_PRO_SUBSCRIPTION_EXPIRED" (DefaultSettingsProviderImpl, R8 zt) is forced false.
Each must match exactly once.

## Until 25 December 2026, from inside the entry

2026-11-16: updated to version 1.23.0 (versionCode 2230, same signer); smoke test + CLI verified.
Source changed from APKPure (armeabi-v7a only) to the Google Play arm64 build.

2026-11-29: updated to 1.23.2 (2232), Play arm64-v8a, same signer; anchors unchanged (dexindex diff: the master
check and subscription getter were renamed by R8, all still 1 match), smoke-tested and CLI without -f; runtime NOT_RUN.

2026-12-03: updated to 1.23.4 (2234), owner-supplied XAPK merged (arm64-v8a), same signer. R8 renamed the master check (o -> t) and the
subscription getter (pt -> lu); the three premium fingerprints are OK-unique on the real matcher (1 match each). No ad SDK is bundled
(only the GMS-internal AdvertisingIdClient), so there is no Disable ads. Disable telemetry added: Firebase Analytics, Sessions and
Performance forced off through the shared manifest-switch helper (no Crashlytics; the Performance reader here is ConfigResolver.j(), which
calls the separate deactivated reader, so the helper gained that shape), plus an early return of SentryAndroid.init anchored on its
"Fatal error during SentryAndroid.init(...)" log string (only SentryInitProvider calls it; the app's own Sentry.capture* calls hit the
no-op hub). Smoke test and CLI without -f passed on 1.23.4 (whole-APK method diff = the 3 premium methods + 5 telemetry methods); runtime NOT_RUN.

2026-12-07: updated to 1.23.6 (2237, Play arm64-v8a, same signer). MonefySmokeTest passed on 1.23.6;
CLI without -f applied Enable Premium and Disable telemetry (10 classes changed); runtime NOT_RUN.

2026-12-11: updated to 1.23.7 (2238, Play arm64-v8a, same signer). MonefySmokeTest 1/0;
CLI 2.1.1 without -f applied both (output 53FB4B98F1E393D4ADC43F7EF07ED83D4FA51ABE3C9E5ADFDD33047D4F1223BB);
premium checks forced (t()/F() true, j() false), Sentry init return-void; anchors unchanged. Runtime NOT_RUN.

2026-12-24 (1.23.7, no target change): opt-in "Hide amounts until tapped": MoneyTextView's only setText and the chart's
onTouchEvent go through the monefy extension. Both class names are kept by R8.

## Newer notes

2026-12-27: updated to version 1.23.9 (2241, Play arm64-v8a, same signer). Both smoke tests pass; CLI without -f applied the default patches
(8 changed methods) and all three (36), manifest unchanged. Runtime NOT_RUN.
