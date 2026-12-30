# BeSoccer

`com.resultadosfutbol.mobile`, `COMPATIBILITY_BESOCCER`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-07 against com.resultadosfutbol.mobile 6.6.0 (versionCode 23005536,
APKPure). The blocklist previously had this app under the wrong package
(com.besoccer). PairIP license check only (no VM shield): the manifest Application is
com.pairip.application.Application, whose attachBaseContext only calls
LicenseClient.checkLicense, so that one call is neutralised for re-signed builds. The
ad-free subscription is server-validated (backend returns an empty AdsConfig for
subscribers) and the app's ad engine is obfuscated, so ads are removed at the SDK.
(Until 2026-10-19 that meant the AppLovin MAX, Unity, Meta and Vungle inits; see below.)
Disable license check is a pre-rule licence bypass the owner kept (2026-10-19).

2026-10-19, 6.6.0 (dex-verified): every ad goes through Google's next-gen Mobile Ads SDK
(com.google.android.libraries.ads.mobile.sdk). AppLovin, Fyber, Moloco, Meta, Unity, Vungle
and Verve are only its mediation adapters and app code never calls MAX, so the old
MAX/Unity/Meta/Vungle hooks were dropped. Disable ads no-ops MobileAds and its Companion's
initialize plus every void that throws without init (rule 9), forces
putPublisherFirstPartyIdEnabled false, and returns early from every void load / loadAd /
loadFromAdResponse on AdView and on BannerAd, InterstitialAd, RewardedAd,
RewardedInterstitialAd, AppOpenAd and NativeAdLoader and their Companions. Anchors are the
SDK's public names, kept by R8. A patch-time scan fails if any app call into MobileAds or a
load lands on an unpatched method. The init listener never fires, so the app's own
"MobileAds initialised" flag stays false and every ad path takes its built-in
not-initialised branch (the one it uses when no WebView is available): app-open and
interstitial/rewarded fail at once and the user action continues, banner and native slots
wait at most 30 s. Smoke test and CLI disassembly pass; not runtime-tested.

2026-11-03: target moved to 6.7.1 (versionCode 23005545, Play arm64 build via gplaydl, same
signing certificate). Both patches apply unchanged: BeSoccerSmokeTest passes (the app still
makes the same nine next-gen SDK calls) and a CLI run without -f applied both; checkLicense
and the MobileAds/load methods disassemble to an immediate return. 2026-11-03 emulator (patched build of the release batch, stock control): two cold starts, no crash.

2026-11-11: updated to the 6.7.1 rebuild with versionCode 23005546 (Play arm64 via gplaydl, same
signer); anchors unchanged; BeSoccerSmokeTest passes.

2026-12-14: updated to version 6.8.0 (versionCode 23005556, Play merged, same signer); smoke test passes,
FingerprintProbe N/A (no Fingerprint declarations), CLI 2.7.0 without -f applied both patches with --validate;
comparison: 53 of 53 targeted methods changed (MobileAds and Companion, every void ad load,
LicenseClient.checkLicense), no other method changed.

2026-12-16: new Disable telemetry on 6.8.0 (same APK). Firebase manifest switches through the shared
helper (Analytics deactivated + ad ID off, Sessions and Performance off); the Crashlytics arbiter's
log line is stripped, so its getter is the synchronized instance ()Z with Log.isLoggable("FirebaseCrashlytics")
in the class holding the collection key. AppsFlyer (public names): start, logEvent, logSession and
logAdRevenue return on every AppsFlyerLib implementation; updateServerUninstallToken stays for push.
Facebook (R8-renamed): the App Events core logEvent (parameter shape + "app_events_killswitch")
returns, and UserSettings' auto-log getter ("auto_log_app_events_enabled") and advertiser ID getter
(the static ()Z reading the field <clinit> fills with the AdvertiserIDCollectionEnabled key) answer
false. The bundled TikTok SDK is never initialised by the app. BeSoccerSmokeTest asserts every step
with stock bodies behind each early return; FingerprintProbe OK-unique, CLI without -f and the full
stock-vs-patched comparison (15 methods changed, manifest and resources unchanged) verified;
runtime NOT_RUN.

## Until 25 December 2026, from inside the entry

2026-12-23: "Disable nags" (features, subscription, rating and survey popups; the gambling notice and the age question stay)
and the opt-in "Hide main tabs" (menu items made invisible in onCreate; Matches stays). Anchors read in the 6.8.0 dex;
smoke test, real matcher
and CLI apply pass; runtime NOT_RUN.

## Newer notes

2026-12-26 (6.8.0, no AppTarget change): opt-in "Hide news tabs" by page id (6 My News, 1 Featured, 3 Most viewed, 5 Latest,
9 Others Sports). NewsPagerFragment.onCreate stores the server's page list or its built-in one in one place; the list is
filtered right before that. The start page was index 1, which can be another page or none now, so it is the place of
"Featured", else the first. When the server sends only hidden pages, all of them stay. Unit and smoke tests, CLI apply
without -f (defaults and all opt-ins) and the stock comparison pass. On the emulator the chosen tabs go, the start page
and swiping stay right with two tabs and one tab left. The server also sends a "Transfers" page now; its id is not in the
APK, so there is no option for it.
