# TV 2 Nyheder

`dk.tv2.nyhedscenter`, `COMPATIBILITY_TV2NYHEDER`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-11-08 against dk.tv2.nyhedscenter 2026.10-10188:RELEASE (versionCode 10188,
Google Play arm64-v8a split set merged with APKEditor; signer CN=Bjarne Lundgren, OU=Digital,
O=TV 2, cert SHA-256 ed472cfc...e819). Native Kotlin app.
  - Disable ads: Google Ad Manager is the only network that serves. Banners load through
    AdManagerAdView.loadAd (the app's Le fa; helper), native slots through AdLoader and
    full-screen slots through InterstitialAd.load; Prebid Mobile only supplies bids, and the
    bundled Gemius AdOcean SDK is never instantiated (no BillboardAd/FullScreenAd callers,
    no layout). Every GMA load entry point is neutered through the shared GMA_LOAD_HOOKS.
    MobileAds.initialize is left alone: NyhedscenterApplication.onCreate calls it and the SDK
    statics keep working.
  - Disable telemetry: Chartbeat Tracker.setupTracker (both overloads) is no-oped, and the
    Bugsnag start call inside BugsnagContentProvider.onCreate is replaced with nop.

Updated 2026-11-13 to 2026.11-10189:RELEASE (versionCode 10189), same signer; the patches
applied unchanged (smoke test + CLI patch without -f).
Smoke-tested; not run on a device.

## Until 25 December 2026, from inside the entry

2026-12-07: updated to 2026.12-10190:RELEASE (10190, Play arm64-v8a, same signer). Tv2NyhederSmokeTest and CLI without -f verified; runtime NOT_RUN.

2026-12-13: updated to 2026.12.1-10191:RELEASE (10191, Play arm64 split set merged, same signer). Bugsnag is now
started from NyhedscenterApplication.onCreate (the provider no longer starts it) and MainActivity reads the client,
so Disable telemetry keeps the client and makes Bugsnag's single HTTP delivery (DefaultDelivery.deliver) return
DELIVERED without a request. Tv2NyhederSmokeTest PASS; no Fingerprint declarations (matcher N/A); CLI 2.7.0 without
-f with --validate applied both patches; full comparison (15 intended methods) and semantic review PASS. Runtime NOT_RUN.

2026-12-16: Chartbeat was not the only analytics SDK. Disable telemetry now also no-ops the Gemius audience
events (shared helper; NyhedscenterApplication starts Gemius and the app sends AudienceEvents) and forces
Adobe's setPrivacyStatus (found by its own log text) to OPT_OUT, so Analytics, Media, Identity and Campaign
Classic stop sending. Disable ads also drops IMA video prerolls: in media3's createMediaSource (found by its
two "Playing media without ads" logs) the ads-loader provider reads as null, so the content plays alone; no
server-side ad insertion is used. Airship push analytics, the Datadog stub and the review prompt stay.
Same held 10191 APK and signer. Tv2NyhederSmokeTest PASS; real probe OK-unique for both new fingerprints (the
2026-12-13 probe "FAIL" only meant the package had no Fingerprint declarations). CLI without -f and the full
stock-vs-patched comparison (20 methods changed, manifest and resources unchanged) verified; runtime NOT_RUN.

2026-12-20 (2026.12.1-10191, no target change): new Turn off video autoplay: the PlayerConfiguration
constructor (toString "PlayerConfiguration(articleUrl=", (String, Z x5)) stores isAutoPlay AND isFullScreen,
so inline players wait for a tap (a stock path for autoplayDisabled articles) and full-screen playback still
starts. Smoke test, real matcher (new fingerprints OK-unique) and CLI apply without -f (bundle a9be8723)
and a stock-vs-patched comparison pass.
Runtime NOT_RUN: both builds stop at the TV 2 login wall (no test sign-ins); patched launches without a
crash.

## Newer notes
