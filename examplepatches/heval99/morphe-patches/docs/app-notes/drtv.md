# DRTV

`dk.dr.webplayer`, `COMPATIBILITY_DRTV`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-29 against dk.dr.webplayer 4.39.0 (versionCode 439000, APKMirror bundle
merged with APKEditor, no native libs; signer CN=DR TV, O=DR TV, L=København, C=DK, cert
SHA-256 0f5de4c3...3743, same as APKPure). The app is the Massive Axis SDK
(axis.android.sdk.*) and R8 keeps its class and member names, as it keeps the Firebase,
Segment and NPAW ones, so kept names are used as anchors here, each paired with a string or
call unique to the method (fingerprints in drtv/misc/telemetry and drtv/player).
  - Disable telemetry: Crashlytics DataCollectionArbiter.isAutomaticDataCollectionEnabled
    and Firebase Performance ConfigResolver.isPerformanceMonitoringEnabled answer false;
    SegmentAnalyticsProvider.initializeSegmentSDK ("writeKey") and NielsenUtilManager's
    initNielsen ("Nielsen_AppSDK") return at entry, leaving their clients null (every reader
    null-checks; live Nielsen tracking only starts once a NielsenUtil was handed over); the
    "npawEnabled" flag reader answers false and initializeNpaw passes false to
    AnalyticsOptions.setEnabled. Firebase Analytics is already deactivated in the manifest.
    ResumePointService (continue watching) and PlayerStatisticsManager (debug overlay) are
    untouched.
  - Auto skip intro: in PlayerFragment.checkForBingMarkerButton(J)V (the progress-tick check
    that calls BingeMarkerUtility.getTimeCodeWrapper and checkSkipThresholdInRange), right
    after the single setViewVisibility(skipButton, 0) the patch calls skipButton.callOnClick(),
    which runs the app's own Skip handler (hide, record, seek to the time code's end + 1 s).
    Only intro/recap codes get the button; end credits and the server's threshold-0 switch
    are left to the app.
  - Allow free rotation (opt-in): PlayerActivity.onResume requests sensorLandscape (6) on API
    27+; the patch requests full sensor (10) instead, which overrides the manifest's 6. The
    player declares orientation in configChanges. Bytecode only, so API 26 and older keep 6.
Skipped: a seek-step patch. ExoPlayerSurface builds the player with
integer/player_forward_rewind_increment, which is already 15000 ms, not the 10 s default.
DrtvSmokeTest asserts every step. The CLI (no -f) applies all three; resources.arsc and
AndroidManifest.xml stay byte-identical; a whole-APK compare shows exactly the 8 intended
methods. Runtime 2026-10-29 (emulator, dev.3 bundle, stock control): the patched cold start
reaches MainActivity and loads the home page with no crash, and the Nielsen SDK that stock
starts at launch stays silent. Playback needs a DR login, so the auto-skipped intro and
portrait rotation have not been seen; the owner accepted a clean start as enough.

2026-11-09: moved to 4.40.4 (versionCode 440400). The only drift was the null-check text of the
skip button (the Kotlin message changed from "fragmentPlayerBinding.skipButton" to "skipButton"),
which the Auto skip intro fingerprint used as an anchor; it now anchors on the method name
checkForBingMarkerButton (kept by the Massive Axis SDK) plus its two BingeMarkerUtility calls.
Bytecode-verified only (smoke test, CLI run); no emulator or device run.

## Until 25 December 2026, from inside the entry

2026-12-03: updated to version 4.40.5 (versionCode 440500, Play merged, same signer). All 8 fingerprints OK-unique on the real
matcher, the inline NPAW/skip-button bodies are identical. Smoke test (fresh) and CLI without -f verified; whole-APK method diff: 8 changed methods, all intended; runtime not run.

2026-12-03 Disable ads (new, bytecode only, runtime not run): the only ad surface is a Smart AdServer banner row, the
'DRX11' page-entry template (front and sports pages; its click handler only opens DR's own pages, so the banners look like
DR's own promos and sign-in nags, inferred from code, not seen at runtime). Anchors, both OK-unique on the real matcher and
kept by R8: DRX11ViewHolder.registerViewItems()V (patch takes the app's own catch path first: binding = null, itemView GONE,
return, so the layout is never inflated and populate() never loads) and SASConfiguration.configure(Context, int) (returns at
entry; the 3-arg overload delegates to it). Step 2 is only safe with step 1: an unconfigured SDK throws on loadAd, and
populate() is the only loadAd caller in the APK (uncapped scan). The sports path still inflates the banner view itself
(AppLargeListHolderFactory / DRX11LegacyViewHolderFactory); the SAS view constructors and lifecycle callbacks read no
state configure() writes (static scan). Whole-APK method diff: exactly 2 changed methods. Side effect (sports path only):
the hidden inner holder reports an empty entry at adapter position -1, so the analytics row position of that page can be
off by one (no functional impact). A blank margin may remain on some pages (runtime not run). Not covered: the entitlement
code is DR's server-side account/offer model.

2026-12-14: updated to version 4.40.6 (versionCode 440600, Play merged, same signer); smoke test and real probe
pass, CLI 2.7.0 without -f applied all 3 default patches with --validate; comparison: 9 of 9 targeted methods
changed as intended, target bodies identical to 4.40.5, no other method changed.

2026-12-20 (4.40.6, no target change): new Keep autoplaying episodes (PlayerViewModel.chainplayTimedOut
answers false and the inactivity if-gtz in shouldAutoPlayNextEpisode becomes nop; next item, countdown > 0
and the kids-profile Autoplay setting stay) and Next episode countdown (opt-in, 1-60 s: the
chainPlayCountdown store in PlayerViewModel.<init> gets the chosen value; it also moves the end board for
episodes without an end-credits marker; Chromecast keeps its own countdown). Smoke test, real matcher (new
fingerprints OK-unique) and CLI apply without -f (bundle a9be8723) and a stock-vs-patched comparison pass.
Emulator: launches without a crash; playback NOT_RUN (needs a DR login).

## Newer notes
