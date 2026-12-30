# Simple Radio

`com.streema.simpleradio`, `COMPATIBILITY_SIMPLERADIO`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-09-29 against com.streema.simpleradio 6.2.0 (versionCode 872,
APKPure universal). App code is not obfuscated. Premium state is entirely local:
SimpleRadioBaseActivity.isPremium() returns mIabService.isInitialized() &&
mIabService.c(), and the IAB service (b9/j) answers c() from SharedPreferences
("iab_premium" boolean OR "iab_subscription_date_end" timestamp in the future).
Ads run through AppLovin MAX mediation (the SDK init key is inline) plus Google
Mobile Ads (AdMob native/interstitial), so "Disable ads" hooks those stable
library surfaces (MobileAds.initialize overloads, MaxInterstitialAd loadAd/showAd).

2026-10-12 APK-finder audit: only distributed as a split bundle (APKMirror BUNDLE /
APKPure-Uptodown XAPK), so apkFileType is APKM; any "universal APK" note below is outdated.

2026-10-13 "Disable ads" fix, smoke-tested on 6.2.0 (872) and 6.2.4 (895, split base).
Before: the banner hook targeted AdView, which has no loadAd, so it matched nothing and
banners kept loading while the patch reported Applied; AdManager interstitials (the
path every non-"admob" AdsExperiment bucket takes), rewarded, rewarded-interstitial,
app-open and MAX banner/rewarded/app-open/native loads were not hooked at all. Now every
listed entry point is mandatory (missing class or method = patch failure): GMA
BaseAdView.loadAd, AdManagerAdView.loadAd, AdLoader.loadAd/loadAds, static load() on
InterstitialAd, AdManagerInterstitialAd, RewardedAd, RewardedInterstitialAd, AppOpenAd;
MAX loadAd on MaxInterstitialAd/MaxAdView/MaxRewardedAd/MaxAppOpenAd/MaxNativeAdLoader
plus every MaxInterstitialAd.showAd. GMA/MAX names are unobfuscated in both versions.
Prebid (6.2.4 only, obfuscated) is not hooked: the app blocks on its demand future with
an untimed get(), and the AdManagerInterstitialAd.load no-op already stops the ad.

2026-10-14 crash fix: with MobileAds.initialize a no-op (released patch too), the ads
manager's MobileAds.setAppVolume(0f) threw IllegalStateException on every cold start while
Remote Config "android_ump_enabled" was not active (fresh install), with or without Enable
Premium. Every concrete static void on MobileAds now returns early and
putPublisherFirstPartyIdEnabled answers false. New anchor for the empty native "Ad" row in
the station lists: the AdsExperiment Boolean stored after "android_search_nativeads_show"
(getter s2() on 6.2.0, x2() on 6.2.4) answers false. Smoke test (both patches, one run)
passes on 6.2.0 (872) and 6.2.4 (895); 6.2.4 CLI-patched without -f and disassembly
checked. Emulator 2026-10-14 (6.2.4, fresh installs, Disable ads alone and with Enable
Premium, 3-4 cold starts each incl. after UMP consent): no crash and no "must be called
prior" exception; no "Ad" card (stock shows it at the top of Recommended); audio plays and
survives background/return; no interstitial; Enable Premium hides the paywall and the
Premium tab. 6.2.0 dropped: only the latest verified version is supported.

2026-10-14: updated to 6.3.0 (versionCode 899, merged bundle, same developer signer as
6.2.4); anchors unchanged: SimpleRadioBaseActivity.isPremium, the "iab_premium" IAB service
(still ta/j), every listed GMA/MAX entry point and MobileAds static, and the AdsExperiment
Boolean after "android_search_nativeads_show" (loader s2(), getter x2() as on 6.2.4). The app
code differs from 6.2.4 only by renumbered lambdas and two Dagger injector classes.

Emulator 2026-10-14 (6.3.0, fresh installs, both patches): no crash incl. after consent, no "Ad" card,
no Premium tab or paywall, audio plays.

## Until 25 December 2026, from inside the entry

2026-11-11: updated to 6.3.1 (versionCode 901): all fingerprints unique on the real matcher; smoke test passed.

2026-12-07: updated to 6.3.2 (908, Play arm64-v8a, same signer). SimpleRadioSmokeTest and CLI without -f verified; runtime NOT_RUN.

2026-12-16: new Disable telemetry on 6.3.2 (same APK and signer): shared Firebase manifest-switch
helper on the R8-shrunk Analytics, Crashlytics, Sessions and Performance readers plus Facebook
App Events (FacebookSdk getAutoLogAppEventsEnabled / getAdvertiserIDCollectionEnabled false,
publishInstallAsync, the core logEvent by shape + kill-switch log line and the
"fb_mobile_activate_app" enqueue return early); AppLovin MAX untouched. SimpleRadioSmokeTest,
FingerprintProbe (7 OK-unique), CLI without -f and the full stock-vs-patched comparison (10
methods changed, manifest and resources unchanged) verified; runtime NOT_RUN.

2026-12-23: "Disable rating prompts" (the one method that decides on and shows them). Read in the 6.3.2 dex; smoke test, real matcher
and CLI apply pass; runtime NOT_RUN.

## Newer notes

2026-12-26, 6.3.2: opt-in "Play last station at launch". Stock only shows the last station, stopped, in the small player
(MainActivity.loadLastPlayedRadio); the patch then presses play through the play button's own call. Once per new main screen,
only for a launcher intent: with no saved state in onCreate, or through onNewIntent (the activity is singleTask, so the icon
sends one there after Android killed the app, the recent apps do not). Home and then the icon brings back the same screen and
plays nothing; so does Back on phones where it only puts the app away. Not during a call or while other sound plays. The call
is a toggle, so the app's own "is it playing or connecting" is asked first.
It comes behind stock's consent request, because Google's library gives out the last start's consent status only after that.
When a consent form (status "required") or the onboarding (willShowOnboarding) is due, that start stays silent. Not covered:
the status is still unknown on the first start that ever asks, and an old consent that Google wants renewed only shows after the request; a form could then open over a playing station. To look at on
the emulator: a first start after an update from a build without the form, and an onboarding start.
Stock lacks it: no text about autoplay, a last station at start, Wi-Fi or mobile data in resources.arsc, no settings screen of
its own (res/xml), and of the pref_ keys only pref_player_reconnect comes near (set by the player, for lost connections).
Unit and smoke tests, CLI apply without -f (defaults and all opt-ins) and the stock comparison pass. On the emulator the
last station plays once after a start from the icon, and not again after a stop by hand, a rotation or a return. With the
consent form due nothing plays. Not tried: a start during a call or other sound.
