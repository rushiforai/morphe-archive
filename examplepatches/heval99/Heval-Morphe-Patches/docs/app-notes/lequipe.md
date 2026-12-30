# L'Équipe

`lequipe.fr`, `COMPATIBILITY_LEQUIPE`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-17 against lequipe.fr 10.69.1 (versionCode 1616) in bytecode only (smoke
test + decompile check; no emulator run yet).
Source: an apkcube .apks (base + split_config.arm64_v8a, so arm64-v8a only) merged with
APKEditor. The apkcube splits are signed by the developer (CN=Xavier Debbasch, OU=Airweb,
SHA-256 6d9f086b...6e59, plus a Google Play source stamp); the merge breaks that signature.
No packer or PairIP.
Disable ads: every native ad goes through Google Mobile Ads / Ad Manager. The banner slots
call AdManagerAdView.loadAd(AdManagerAdRequest) and the bidding interstitial calls
AdManagerInterstitialAd.load from R8-renamed coroutines, so the patch anchors on the GMA
library classes only: every concrete void load / loadAd / loadAds on BaseAdView, AdLoader,
AdManagerAdView, AdManagerInterstitialAd, InterstitialAd, RewardedAd,
RewardedInterstitialAd and AppOpenAd returns at once (the app's two loads and the mediation
adapter's BaseAdView / InterstitialAd loads are mandatory), and the patch fails if any GMA
load call in the APK resolves to an unpatched method or the app stops calling the two Ad
Manager loads. Rule 9: all MobileAds static voids return at once (registerWebView, which
fr.lequipe.ads.a calls, is mandatory) and putPublisherFirstPartyIdEnabled answers false.
Teads (TeadsAdapter) and Equativ (SASGMAMediation*Adapter) only fill through GMA mediation
and Prebid / Amazon bid into the Ad Manager request, so they are covered. The ad listeners
get no callback, so a slot that reserves space before loading may stay blank.
Known limitations: Taboola Classic widgets (sponsored content, TBLClassicUnit) are not
covered, nor are ads inside L'Équipe's web/PWA pages. The paywall (Piano/Purchasely) is
server-side and untouched. LequipeSmokeTest asserts every hook.

Decompile-checked 2026-10-17 (CLI, no -f): the 9 GMA classes above change, every load and
MobileAds static void starts with return-void, putPublisherFirstPartyIdEnabled returns 0,
and the app's banner and interstitial call sites still call the patched loads.

Emulator 2026-10-17: not runnable here. The 10.69.1 source was arm64-only React Native, and on the x86_64
emulator SoLoader never finds its arm64 libs, so stock and patched both crash at start with the
same AssertionError (environment, not the patch). The target is EXPERIMENTAL until it is
checked on an arm64 device: ads gone, no empty boxes, no crash. Shipped in v1.17.0 as
experimental and on by default (owner decision; the arm64 device check is still pending).

2026-10-23: target moved to 10.70.0 (versionCode 1620; APKPure XAPK, armeabi-v7a only, same
Airweb signing certificate). The GMA library anchors are unchanged; the app's banner and
interstitial callers were only renamed by R8. Smoke test and CLI decompile (no -f; the same
25 GMA methods change) pass; not run on the emulator (an armeabi-v7a APK doesn't install on
it). Still experimental (arm64 device check pending).

2026-11-11: updated to 10.71.1 (versionCode 1626; Play arm64-v8a build via gplaydl, same Airweb
signer). The GMA library anchors are unchanged; LequipeSmokeTest passes. This is the first
arm64-v8a build of the target (earlier targets were armeabi-v7a only). Still experimental.

2026-12-22: updated to version 10.74.0 (versionCode 1640, Play, same signer), no patch code changed. The Piano
sender has a tenth send method (page.display with the offer campaign), which Disable telemetry already covers.
LequipeSmokeTest PASS, CLI 2.7.0 --validate without -f applied both patches, full comparison: 46 changed
methods = targets. Runtime NOT_RUN.

## Until 25 December 2026, from inside the entry

2026-11-22: updated to 10.72.0 (versionCode 1627, same signer); LequipeSmokeTest passes, anchors unchanged. APK from Play; smoke test, CLI 2.1.1 without -f and a 25-method whole-APK diff (GMA ads classes) done; not run on a device.

2026-12-07: updated to 10.73.0 (1631, Play arm64-v8a, same signer). LequipeSmokeTest and CLI without -f verified; runtime NOT_RUN.

2026-12-15: new "Disable telemetry" on 10.73.0 (held APK = target): Firebase Analytics/
Crashlytics/Sessions/Performance manifest switches forced in the bytecode (shared helper;
the deactivated flag also outlasts the consent listener), Chartbeat never set up
(Tracker.setupTracker terminal overload returns) and its app wrapper (user status, page
view, left view; found by log lines) returns Unit, every suspend send method of the app's
Piano Analytics sender (tag "PianoAnalyticsSender"; page/click/publisher/media events)
returns Unit, and Facebook app events are off (AppEventsLoggerImpl.logEvent funnel,
getAutoLogAppEventsEnabled false). Consent and the cookie wall are untouched. Smoke test
and real matcher run on 10.73.0; CLI 2.7.0 without -f applied it and the full comparison shows
20 changed methods = targets. Runtime NOT_RUN. Taboola is still not covered by Disable ads.

## Newer notes
