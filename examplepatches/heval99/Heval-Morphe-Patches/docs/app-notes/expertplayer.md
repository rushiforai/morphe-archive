# TV Smarters Player Expert

`app.expert.player`, `COMPATIBILITY_EXPERTPLAYER`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-11 against app.expert.player 11.2.0 (versionCode 306) from APKPure's XAPK
(base + arm64 and locale splits, merged with APKEditor). Flutter app: its logic and premium
checks are native Dart (libapp.so), which bytecode patches cannot change. PairIP license
layer only (com.pairip.licensecheck; no VMRunner/SignatureCheck): Disable ads no-ops
LicenseClient.checkLicense(Context), which otherwise kills a non-Play install (a pre-rule
licence bypass the owner kept, 2026-10-19). (The earlier "No PairIP" note was wrong.)

Re-verified 2026-10-19 (smoke test, CLI without -f, apkanalyzer): Disable ads no longer
blocks MobileAds.initialize (Dart awaits its listener; the 2026-10-11 patch no-op'ed the
FlutterMobileAdsWrapper init thread's run()). Every google_mobile_ads plugin load (anchors:
the load* channel strings in onMethodCall, the onAdFailedToLoad event strings, the "Ad for
following adId already exists" trackAd string) reports NO_FILL to Dart through a
morpheFailLoad helper on the AdInstanceManager, and the GMA load entry points (BaseAdView /
AdManagerAdView.loadAd, AdLoader.loadAd(s), the static full-screen loads) return at once as
a backstop. Dart uses banner, interstitial, rewarded-interstitial and app-open ads
(libapp.so channel names). Not run on a device.

2026-10-25: updated to version 11.3.0 (versionCode 309; APKPure XAPK merged, same signer);
ExpertPlayerSmokeTest passes on patcher 2.0.0 after one fix. Disable ads anchors unchanged.
Enable Premium (opt-in) pinned RevenueCat's EntitlementInfo by its R8 name (G5.M in 11.2.0,
d6.J now) and failed to match; it now finds the class by RevenueCat's toString literal
"EntitlementInfo(identifier='" and takes its only (String, Z isActive, ...) constructor,
which still forces isActive (p2) true. No R8 name is pinned any more.

## Until 25 December 2026, from inside the entry

2026-12-10: updated to 11.9.0 (versionCode 323) from the official
https://iptv-expert.app/apk redirect (single APK, 204,093,322 bytes, sha256
6af4bd20...e301, arm64-v8a/armeabi-v7a/x86_64, targetSdk 36). The direct build is signed
O=IPTV (d27f7ca4...41b0), not the Play key; the owner trusted it on 2026-12-09, and both
certs stay accepted. It has no com.pairip classes, so Disable ads skips the license step
when the fingerprint is absent. FingerprintProbe: EntitlementInfo toString OK-unique;
PairIP absent. ExpertPlayerSmokeTest 2/0; CLI 2.1.1 without -f Applied both; independent
bytecode verification PASS (outputs byte-identical); runtime NOT_RUN.

2026-12-16: Enable Premium fix on 11.9.0 (323). Forcing EntitlementInfo.isActive alone
does nothing for a never-purchased account because RevenueCat has no EntitlementInfo
entries to mark active, so EntitlementInfos' active map stayed empty. The patch now also
injects a synthetic active "premium" EntitlementInfo into both the all and active maps
from the EntitlementInfos(Map, Verification) constructor; the constructor is found by
shape (Map first parameter plus an isActive field read of EntitlementInfo), and the two
helpers are added to the toString-resolved EntitlementInfo class, so no R8 name is pinned.
Smoke PASS; CLI 2.7.0 without -f Applied Enable Premium; bytecode comparison PASS; runtime
NOT_RUN (Dart premium UI unverified).

## Newer notes

**2026-12-26.** The smoke test applies all patches in one run (before: one run per patch). The description of Disable ads no
longer names the license step, which is skipped on 11.9.0.

**2026-12-27.** Updated to version 12.0.2 (versionCode 331, official direct link, same O=IPTV signer, sha256 6bc41dfc...9dc). No PairIP class, so the
license step is still skipped. Smoke test, CLI without -f and both comparisons (defaults 21 changed methods, with Enable Premium 25) pass, manifest unchanged.
- morphe-test, stock against Disable ads: start, theme, rotation, scroll, three fresh starts, adding a playlist, all six tabs and playback work, no crash.
  Stock requests ads (HTTP 403 on the emulator, "Ad failed to load"); patched requests none, only the ad SDK's own start line is left in the log.
- One of the two test streams says "Content not available" in stock as well. The offer page at the start is the app's own and stays.
- Enable Premium on 12.0.2: runtime NOT_RUN.
