# 433

`com.football433`, `COMPATIBILITY_FOOTBALL433`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Smoke-tested 2026-10-17 against com.football433 2.3.548 (versionCode 868, APKPure XAPK
merged, arm64-v8a only; APKMirror has no listing). Signer: the Play app-signing key
(CN=Android, O=Google Inc., SHA-256 87a49808...b2d0) with a Play source stamp
(2026-09-30), so there is no developer certificate to compare. Launcher label
"433 Football". A Flutter app: the UI is Dart (libapp.so); the Java plugins are R8-renamed,
so every anchor is a method-channel string, a kept SDK class/method name or a method shape.
Disable ads: AdMob / Ad Manager ads come only from the google_mobile_ads plugin (Dart in this
build uses loadBannerAd, loadAdManagerBannerAd and loadRewardedInterstitialAd). The
AdInstanceManager is found by its onAdFailedToLoad event method ("adId", "eventName",
"onAdFailedToLoad", "loadAdError"; (int, FlutterLoadAdError)V) and trackAd ("Ad for
following adId already exists: %d"), whose first parameter is FlutterAd. In
GoogleMobileAdsPlugin.onMethodCall (the (MethodCall, Result)V with every load* string) each
of the 9 load cases calls trackAd(ad, adId) and then the ad's no-arg load; those 9 calls
resolve to 8 load methods (the fluid ad inherits the Ad Manager banner's) and cover all 9
concrete FlutterAd classes. Each load now calls a new manager helper (morpheFailLoad(I)V)
that builds FlutterLoadAdError(3 = NO_FILL, "com.google.android.gms.ads", "Ad blocked",
null) and passes it to onAdFailedToLoad, and returns before any ad view or SDK call. The
plugin codec writes the null ResponseInfo as null; the platform-view factory returns an
empty View for an ad without a view; show and immersive-mode calls null-check the ad.
MobileAds.initialize (and with it Liftoff/Vungle adapter init, which loads no ads) and
the unused preloader (MobileAds#startPreloading is absent from libapp.so) are untouched.
Rewarded interstitials fail to load like every other ad. Football433SmokeTest asserts the
helper and every load prologue.

Decompile-checked 2026-10-17 (CLI, no -f): the helper, all 8 load prologues (+5
instructions each, nothing dropped) and the untouched onMethodCall/initialize match.

Emulator 2026-10-17 (stock control, same test key, ARM translation): stock shows the Home
carousel ad, the Matches "Sponsored" card and banner, and match-overview/line-ups banners;
patched shows none of them and leaves no ad box (a little extra spacing on the match
overview), no ad log lines in 60 s idle (so no retry loop), no crash in either build. The
wallpaper "Download [AD]" button: stock plays a rewarded ad first; patched downloads at
once. That is the app's own reaction to the failed load, not a patched reward path.

2026-10-23: target moved to 2.3.585 (versionCode 905; APKPure XAPK, armeabi-v7a only, same
signing certificate). Only R8 renames (plugin classes P8 -> w9, UXCam/Branch handlers); every
string and shape anchor is still unique and the smoke test passes unchanged. CLI decompile
(no -f): 28 hooked methods change plus the added NO_FILL helper, resources byte-identical.
Not run on the emulator (armeabi-v7a only, which the emulator cannot install).

2026-11-07: updated to 2.3.608 (Play arm64 build via gplaydl, versionCode 928, same signer;
the fixture is now arm64 instead of the old armeabi-v7a APKPure XAPK), all patches apply unchanged; smoke + CLI without -f.
Runtime not run yet; smoke test and CLI run only.

2026-11-25: updated to 2.3.646 (Play arm64 build via gplaydl, versionCode 966, same signer 87a49808...b2d0).
Anchor diff against 2.3.608: every string anchor is still OK-unique; only R8 renames (plugin w9 -> zj, UXCam
handler T7/g.u -> wg/c.m, Branch n3/x -> q7/z); the Branch fingerprint still matches its two readers. Smoke test
passes; CLI without -f changed 14 classes (helper, 8 load prologues, UXCam, Airship, Branch, manifest).

2026-12-13: updated to 2.3.674 (Play arm64 build, versionCode 994, same signer 87a49808...b2d0). R8 now
inlines most google_mobile_ads plugin load bodies into its onMethodCall (only 2 of 12 trackAd sites still call
a FlutterAd load; the rest call the GMA SDK directly), so the plugin-load design no longer applies. Disable ads
now works at the SDK level (shared failGmaSdkLoads): every static load of InterstitialAd,
AdManagerInterstitialAd, RewardedAd, RewardedInterstitialAd and AppOpenAd hands its XxxLoadCallback to a new
static AdLoadCallback.morpheFailLoad, and BaseAdView.loadAd / AdManagerAdView.loadAd hand the view to a new
static BaseAdView.morpheFailLoad (its AdListener, if set); both report LoadAdError(3 = NO_FILL, "No fill",
"com.google.android.gms.ads", null, null) to onAdFailedToLoad and the load returns before any request.
AdLoader.loadAd/loadAds return silently (no stable listener); libapp.so has no loadNativeAd, its load* channel
methods are only loadBannerAd, loadAdManagerBannerAd and loadRewardedInterstitialAd. The plugin's banner
listener and rewarded-interstitial callback forward the failure to Dart as before. Smoke test, CLI 2.7.0 without -f and a full
stock-vs-patched comparison (31 methods changed, 2 helpers added, all intended) pass; runtime NOT_RUN.

## Until 25 December 2026, from inside the entry

2026-12-17: updated to version 2.3.688 (Play arm64 build, versionCode 1008, same signer). Football433SmokeTest
PASS; CLI 2.7.0 without -f; full comparison: 31 changed methods + 2 helpers, as on 2.3.674. Runtime NOT_RUN.

## Newer notes
