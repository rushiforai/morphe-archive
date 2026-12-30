# Librera

`com.foobnix.pdf.reader`, `COMPATIBILITY_LIBRERA`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-10 against com.foobnix.pdf.reader 9.4.20 (versionCode 7175) from APKPure.
No PairIP and no billing library in the free app. Ads are Google Mobile Ads, gated by
AppsConfig.isShowAdsInApp(Context) (MobileAds init, interstitial/banner/reward checks) and
ADS.isRewardActivated() (the interstitial, banner and reward show paths). The Pro build is a
separate paid listing, so this patch is ads-only.

2026-11-04: updated to version 10.0.22 (versionCode 7536; Play download via gplaydl, a single
arm64 APK, same CN=Ivan Ivanenko signer). 10.0 is R8-obfuscated (AppsConfig/ADS renamed and
merged, the GMA public API renamed, the banner path gone), so the gates are found by their
log lines: isShowAdsInApp is the (Context)Z logging "no-ads old device..." before its Pro app
package check "com.foobnix.pro.pdf.reader" (it gates MobileAds init in LibreraApp.onCreate and every rewarded
and interstitial load in AdsFragmentActivity.onResume), and every ()Z logging
"isRewardActivated" is forced true (ADS's own, now static, plus the copy R8 inlined into
AdsFragmentActivity). LibreraSmokeTest asserts both; CLI without -f applies it. Not
runtime-tested.

## Until 25 December 2026, from inside the entry

2026-11-11: updated to 10.0.31 (versionCode 7572): all fingerprints unique on the real matcher; smoke test passed.

2026-11-25: updated to version 10.1.18 (versionCode 7688, Play via gplaydl, arm64 APK): signer unchanged
(CN=Ivan Ivanenko). dexindex scan vs 10.0.35: "no-ads old device" still one (Context)Z, the
"isRewardActivated" ()Z still two (obfuscated names rotated; the isShowAdsInApp body differs only
in branch polarity); LibreraSmokeTest passed, CLI patch without -f applied and the three changed
methods were disassembled (apkanalyzer). Not runtime-tested.

2026-12-03: updated to version 10.2.23 (versionCode 7796, Play, arm64 APK, same signer). Both fingerprints
were renamed by R8 only (bodies identical): "no-ads old device" OK-unique on the real matcher, "isRewardActivated"
two matches as designed (ADS copy + the copy inlined into AdsFragmentActivity). No new ad, billing or
telemetry SDK (dexindex xrefs). Smoke test; runtime not run.

2026-12-13: updated to 10.2.39 (7860, Play arm64, same signer). The ad gate now takes a ContextWrapper (e8.b),
so IsShowAdsInApp matches its parameter by the android.content.Context prefix. LibreraSmokeTest, FingerprintProbe
(IsShowAdsInApp OK-unique, IsRewardActivated two matches by design), CLI without -f and a full stock-vs-patched
comparison (3 methods changed, no new ad or analytics SDK, resources identical) verified; runtime NOT_RUN.

2026-12-17 updated to 10.2.51 (7908): smoke test PASS; CLI 2.7.0 without -f; full comparison shows the 3 intended ad hooks only. Runtime NOT_RUN.

## Newer notes
