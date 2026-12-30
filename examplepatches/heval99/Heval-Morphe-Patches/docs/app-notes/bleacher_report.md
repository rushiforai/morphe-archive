# Bleacher Report

`com.bleacherreport.android.teamstream`, `COMPATIBILITY_BLEACHER_REPORT`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Written 2026-10-17 against com.bleacherreport.android.teamstream 11.12.0.33 (versionCode
54053, APKMirror bundle), developer signer CN=Sam Parnell, OU=Bleacher Report (cert SHA-256
60baa405...a4f0). The app (com.bleacherreport.phoenix) and its Kotlin runtime are R8-renamed
but keep .source names and toString strings; Unit and Result.failure are copied from the
patched methods' own code, never hard-coded. Launch tasks are found by the task id string in
their config's <clinit>, the LaunchTask base by its "...launchtaskmanager.LaunchTask" cast
message and ExecutionResult.Success by "Success(taskId=".
  - Disable ads: AdConfigInteractorImpl ("getFeaturesAdConfig() " + "Returning hardcoded ad
    config") answers Result.failure(AdConfigException) at entry; AdContentInserterImpl
    (AdContentInserterImpl.kt, "content"/"ads"/"channelAdUnit") gets an empty ad list and no
    alerted ad; AdsManagerImpl loadAd ("Ad Unit is missing in ") returns at once, loadSplashAd
    ("loadSplashAd() ad=") answers its "Ad Unit is missing" failure and the Amazon DTB start
    ("Amazon Services SDK could not be started") returns Unit; AdSetupLaunchTask and
    SplashAdLaunchTask answer Success(taskId). Rule 9: every MobileAds static void returns at
    once (initialize and registerWebView mandatory), putPublisherFirstPartyIdEnabled is false.
    Video ads are server-stitched (SSAI) into the streams and are not patched.
  - Disable telemetry: MParticleLaunchTask (mParticle and its Apptentive kit),
    DatadogLaunchTask and ComScoreLaunchTask answer Success; every comScore Analytics static
    void returns at once; Crashlytics DataCollectionArbiter ("firebase_crashlytics_collection_
    enabled manifest flag") answers false; the 3 Branch reads of "bnc_tracking_state" are
    forced to true (tracking disabled; the SDK still starts); Beam PersistentEventQueue.add
    ("EnrichedEventQueue.add(): exception") and EventQueueMonitor ("onTaskExecution skipped,
    mode is ") return Unit; CanonicalEventInteractorImpl ("br-braze-event-forwarding", 2 args)
    returns Unit, so no Braze custom events. Braze init/push, OneTrust consent, IsdkLaunchTask
    and Prism/PSM are not touched.
  - Hide betting content: the ChannelItemsMapper.kt Stats mapper answers null for the
    StatsItemType betting/odds/line/prop types (Stats found by "Stats(type="); the
    OddsStateMapper.kt and TrendingBetsStateMapper.kt module mappers answer null; the Scores
    model ("Scores(calendarNavigation=") stores no bettingLink / bettingDisclaimer.
BleacherReportSmokeTest asserts every hook. Decompile check passed. Emulator (morphe-play)

2026-10-17, stock re-signed vs all three patches: no crash, consent still shown, home / Scores
/ gamecast / alerts / article / NFL channel render; stock showed native ads and empty ad gaps,
patched none; no Datadog / comScore / Branch / DoubleClick traffic; Braze push token
registered on the patched build. Betting removal not seen on screen: no game tested showed
odds in stock either. ANRs on both builds came from the emulator's software video decode.

Updated 2026-11-13 to 11.14.0.35 (versionCode 54488, APKMirror bundle merged; signer
unchanged, cert 60baa405...a4f0). Work started 2026-11-13. Re-anchored for this build:
  - Disable ads steps 1 and 3: R8 inlined Result.failure(Throwable) into a new kotlin
    Result.Failure(Throwable) (Lkotlin/t$a;), so the failure Result is copied from whichever
    shape the method uses (static call or inlined constructor).
  - Disable ads step 2: the feed ad inserter lost its "content"/"ads"/"channelAdUnit"
    null-check strings (now getClass() calls); found by AdContentInserterImpl.kt plus shape.
  - Launch tasks: the LaunchTask base lost its "...launchtaskmanager.LaunchTask" cast message;
    found as the abstract LaunchTask.kt class whose equals reads its own config field.
  - Hide betting content step 1: the Stats item mapper moved from a static ChannelItemsMapper.kt
    method a(Stats, model) to an instance GamecastItemMapperImpl.kt method a(model, Stats); the
    Stats register (p2, above v15) is now computed from the parameter index.
Verified: BleacherReportSmokeTest passes (1 run, 0 skipped) for all three patches; morphe-cli
1.19.0 without -f applied Disable ads, Disable telemetry and Hide betting content; every step
was disassembled in the patched APK with apkanalyzer (ad config failure, feed inserter, loadAd /
loadSplashAd / Amazon init, AdSetup and SplashAd launch tasks, MobileAds statics, MParticle,
Datadog and comScore launch tasks, comScore statics, Crashlytics, 3 Branch reads, Beam queue
add and monitor, Braze forwarding, Stats mapper, Odds and TrendingBets mappers, Scores
betting fields). Runtime not run.

## Until 25 December 2026, from inside the entry

2026-12-17: updated to version 11.16.0.40 (versionCode 55089, same signer). AdContentInserterImpl.insert gained a seventh String
parameter; the fingerprint now accepts the six known parameters plus an optional trailing String (p2 and p5 keep their meaning).
BleacherReportSmokeTest PASS, FingerprintProbe 16 fingerprints OK (Branch tracking-state reader 3 matches by design), CLI 2.7.0 without -f
applied all three patches; full comparison: 52 methods changed, all intended (20 ads, 28 telemetry, 4 betting), manifest unchanged,
only the baseline profiles differ. Runtime NOT_RUN.

2026-12-23: opt-in "Hide main tabs" (the bottom list is filtered by route where the bar is built) and "Disable update prompts"
(optional prompt only; the required-update screen stays). Anchors read in the 11.16.0.40 dex; smoke test, real matcher
and CLI apply pass; runtime NOT_RUN.

## Newer notes
