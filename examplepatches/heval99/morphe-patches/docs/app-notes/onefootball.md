# OneFootball

`de.motain.iliga`, `COMPATIBILITY_ONEFOOTBALL`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-09-18 against OneFootball 15.142.0 (versionCode 1044958885) from APKMirror.
The app code is obfuscated; all ads run through Google Mobile Ads
(com.google.android.gms.ads), so the "Disable ads" patch hooks that stable library
surface (initialize, every load/loadAd and the app-open preloader). No premium tier
was found in the readable code - the patch targets ads only.

Verified 2026-10-07 against 15.145.0 (versionCode 1044999406, APKMirror): Disable ads
applies unchanged; OneFootballSmokeTest passes.

2026-10-12 APK-finder audit: only distributed as a split bundle (APKMirror BUNDLE /
APKPure-Uptodown XAPK), so apkFileType is APKM; any "universal APK" note below is outdated.

2026-10-14: Disable ads also neutralises the other MobileAds statics (rule 9).

2026-10-17: updated to version 15.146.0 (versionCode 1045009496, APKMirror bundle arm64-v8a +
armeabi-v7a, merged). Signer CN=Appsolute, OU=SD, SHA-256 5099231f...56ab (the same cert as the
15.145.0 file), with a Play source stamp. Every GMA anchor is unchanged and unique.
15.142.0 and 15.145.0 dropped (latest verified version only). Smoke-tested and CLI
decompile-checked (all 27 GMA hooks, nothing dropped). Emulator 2026-10-17: not usable.
Stock and patched both crash at start in native code (JuceInvocationHandler, the same pc)
under ARM translation, so ads and push were not checked at runtime. Airship registered a
channel on both re-signed builds; whether Firebase push needs Spoof signature is still open.
(Superseded 2026-10-23: 15.147.0 starts fine on the emulator, stock and patched; see below.)

## Until 25 December 2026, from inside the entry

2026-12-20 (15.155.0, no target change): new Disable rating prompts (ShowReviewReminder.onStart returns at once),
Hide main tabs (build-time options; gotos over the chosen tab blocks in
BottomNavigationConfiguratorImpl.showDefaultBottomNavigation, a saved hidden tab falls back to HOME in
OnefootballActivity.getBottomNavigationActiveTab), Default match tab (a null or OVERVIEW page type in
Activities$MatchOverview.newIntent becomes the chosen one, so notifications and links that name Overview
also open it) and Clean shared links (utm_* parameters dropped from match, video and deep-link shares).
Hide main tabs only acts on the native bar: with the server flag flutter_bottom_navigation on, the Flutter
container is used instead. Start tab not built: the launcher, not getBottomNavigationActiveTab, picks the
first screen. Smoke test, real matcher (new fingerprints OK-unique), CLI apply without -f and a stock-vs-patched
comparison pass (Clean shared links fixed to clean both match-link builds, bundle 1c9660e5). Emulator: native bar
live, TV tab gone, matches open on Line-up, no crash.

2026-10-23: updated to version 15.147.0 (versionCode 1045019512; APKMirror bundle,
every ABI; signer CN=Appsolute OU=SD, cert SHA-256
5099231f83f0f6d011f15287f37fe37b6392f97b9908f6f44ea6cb86d44356ab, confirmed by APKPure).
All GMA load/init hooks are unchanged (dexindex diff vs 15.146.0) and
OneFootballSmokeTest passes; 15.146.0 dropped (latest verified version only).
Emulator (stock control): no crash; the Home banner ad and all GMA traffic are gone.
The in-feed "Ad Break" slot (home and match page) stayed as an empty skeleton box.

2026-10-24: Disable ads also (1) makes both native ad component parsers
(AdvertisingComponentParser / AdvertisingPlaceholderComponentParser.parse) return
null, so ComponentParserRegistry leaves those components out (anchors: parse shape
(String, I, ComponentModel, protobuf Any) -> ComponentModel plus the generated
Ads$AdComponentProperties / Ads$PlaceholderAdComponentProperties parseFrom call), and
(2) answers the Flutter getAdData / getOMPAdData bridge calls with the app's own
result.error("Ad Blocked") at once (handle(MethodCall, Result)V holding the channel
method name), so Dart no longer waits on a load that never ends. OneFootballSmokeTest
asserts both; CLI (no -f) Applied, 32 methods changed and all intended (decompile).
Emulator vs stock: no crash, no Google ad traffic, match page ad slots gone with no
gap, Home banner gone. Known limit: the Home feed's "Ad Break" card keeps its grey
skeleton. It is a Dart-only placeholder (feed fetched and decorated in Dart; stock
shows the same skeleton on any no-fill) and no native lever removes it. Other Dart
feeds (e.g. a competition News feed) were not rechecked and likely behave the same.

2026-11-03: updated to version 15.148.0 (versionCode 1045029590; owner-supplied
APKCube .apks merged, arm64-v8a; same signer CN=Appsolute OU=SD, 5099231f...56ab).
Disable ads applies unchanged: every GMA hook, both ad component parsers and both
Flutter bridge handlers still match. OneFootballSmokeTest passes; CLI (no -f)
Applied and the changed methods decompile as intended. 15.147.0 dropped (latest
verified version only). 2026-11-03 emulator: stock and patched both hit a splash ANR under emulator load (not the patch); no crash.

2026-11-11: updated to version 15.150.0 (versionCode 1045049820; Google Play, arm64-v8a
split bundle merged; signer CN=Appsolute OU=SD, cert SHA-256 5099231f...56ab, matches).
R8 renamed the protobuf Any class (com.google.protobuf.Any -> Lkq0;) that both ad
component parsers take as their fourth parameter, so those two fingerprints now
accept any object type there (the rest of the parse shape and the generated
Ads$...ComponentProperties.parseFrom call are unchanged); both match uniquely again.
The getAdData / getOMPAdData handlers are unchanged. The Google Mobile Ads SDK is not:
15.150.0 ships it R8-compacted (84 classes against 661): InterstitialAd, RewardedAd,
AppOpenAd and AdLoader are renamed, AppOpenAdPreloader is gone, and MobileAds.initialize /
openDebugMenu are renamed (a / b). Disable ads is reworked on stable anchors: the shared
Flutter google_mobile_ads plugin hook (all eight concrete loads report NO_FILL), every MobileAds
static void neutered (no names required; a static void taking Context must exist), and the
native loads found by signature (void taking an AdRequest / AdManagerAdRequest inside
com.google.android.gms.ads, static void (Context, String, request, ...) anywhere; the
BaseAdView and AdManagerAdView loadAd are required). Smoke test passes; CLI (no -f)
Applied, 24 classes changed, MobileAds / BaseAdView / AdLoader disassembled (apkanalyzer).
15.148.0 dropped (latest verified version only). Not run on an emulator.

2026-11-14: added "Disable telemetry" and "Hide betting content" (default off) on 15.150.0.
Telemetry anchors: PreferencesImpl.isTrackingOptedOut() forced true (silences the Adjust
and Firebase destinations of TrackingImpl and opts RudderStack out); the Adjust public
statics that send data (trackEvent, trackAdRevenue, ..., onResume/onPause, setPushToken,
setReferrer, processDeeplink, enable) return early while the listener-taking ones stay,
and initSdk calls Adjust.disable() first, because a never-initialised Adjust queues
getAdid / getAttribution callbacks and never answers them; comScore Analytics.start();
the Firebase manifest switches (Analytics, Crashlytics, Sessions, Performance) in
bytecode; the three Flutter tracking channels (logEvent, trackXpaEvent,
trackMatchesStreamFilterEvent) answer success(0) like stock; Facebook App Events (the
core logEvent by shape (String, Double, Bundle, Z, UUID) plus "app_events_killswitch",
and the App Events enqueue, a second layer behind it, by "fb_mobile_activate_app"). Push (FCM,
Airship, firebase_core) is untouched. Known gaps: the native Avo Inspector calls, Airship
custom events (left alone for push), the Facebook activateApp / publishInstall path
(not hooked; auto-logging is already off in the manifest), and the native odds poll (DefaultBettingRepository), which the betting patch
does not stop. Betting: the "betting_card_enabled" and "legacy_betting_card_enabled"
flags read off through AllRemoteFeatureFlags.getFeatureFlagValueByFeatureFlagKeyAsString
(Flutter) and AbstractFeatureFlag.getValue (native); the visible effect is unproven at
runtime. Runtime NOT_RUN (owner declined emulator run 2026-11-14).

2026-11-18: updated to version 15.151.0 (versionCode 1045059947, same signer).

2026-11-25: updated to version 15.152.0 (versionCode 1045068677; Google Play, arm64-v8a
split bundle merged; signer CN=Appsolute OU=SD, cert SHA-256 5099231f...56ab, matches).
Disable ads, Disable telemetry and Hide betting content apply with no patch code change (smoke test plus a per-class stock-vs-patched apkanalyzer diff of the 45 changed classes);
15.151.0 dropped (latest verified version only). Runtime NOT_RUN.

2026-12-07: updated to 15.153.1 (1045087335, Play arm64-v8a, same signer). OneFootballSmokeTest passed;
CLI without -f applied Disable ads, Disable telemetry and Hide betting content; runtime NOT_RUN.

2026-12-17: updated to 15.155.0 (1045100638, Play arm64-v8a, same signer), no patch code change. OneFootballSmokeTest
(both tests) PASS, FingerprintProbe 14/14 OK-unique, CLI 2.7.0 without -f applied all four patches; full comparison: 99 methods
changed, all intended (GMA/Flutter ad loads and parsers, Adjust/comScore/Facebook/Firebase/Flutter tracking handlers, betting flags,
Exact times redirects), manifest unchanged, only the baseline profiles differ. Runtime NOT_RUN.

2026-12-23: Hide team and competition tabs and Default team and competition tabs added (opt-in,
build-time options). Smoke test, real
matcher and CLI apply pass; runtime NOT_RUN.

2026-12-24 (15.155.0, no target change): opt-in "Start tab" (Matches, TV) in FastLaunchSplashScreenActivity.goHome(),
the page a normal start opens, and "Hide main tabs" now also covers the Flutter bar (MainContainerNavigation.buildRoute).

2026-12-24: updated to version 15.156.1 (versionCode 1045110502, same signer). Smoke test and real
matcher pass; CLI without -f applied the default patches and, in a second run, the opt-in ones too. Stock
comparison of the defaults: 69 methods in 39 classes, manifest unchanged. "Hide main tabs" follows
buildRoute's new titles parameter and "Start tab" openDiscovery's single flag. Seen on the emulator
(native bar): only Home and Games are left, and a fresh start opens Games. The Flutter
bar and the TV start tab were not seen.

## Newer notes

**2026-12-26.** Description texts corrected (patch interaction audit), no code change.
