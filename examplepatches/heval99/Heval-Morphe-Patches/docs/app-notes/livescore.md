# Livescore

`com.livescore`, `COMPATIBILITY_LIVESCORE`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-08-20 against livescore.apk v9.9.1 (universal, Android 7.0+).
AdsRemovalSettings.areAdsDisabled()Z is the single ad gate checked by
BannerManagerImpl, InterstitialAdsUseCase, MpuAdsConfig, HeroPlacementUseCase,
CoverageSponsorshipSettings and AnnouncementBannerUseCase. Class and method
are un-obfuscated in com.livescore.ads.config.

Re-verified 2026-09-17 on 10.1 with morphe-cli -f: Disable ads still applies.

Verified 2026-10-07 against 10.2.1 (versionCode 2188, APKPure): Disable ads applies
unchanged; LivescoreSmokeTest passes.

2026-10-14: updated to 10.3.1 (versionCode 2226, single APK, signer CN=Sebastian/O=Cloeme
as on 10.3); anchors unchanged: AdsRemovalSettings.areAdsDisabled()Z keeps its name, body and
the same six callers. Only the latest verified version is supported.

Emulator 2026-10-14 (10.3.1): no banner, interstitial or gap (stock shows a test banner and an
interstitial); no crash. The bookmaker "Match odds" sponsor card (AD tag) is an app widget and stays.

2026-10-17: updated to version 10.3.2 (versionCode 2230, APKMirror universal APK, same signer
CN=Sebastian/O=Cloeme, cert SHA-256 82bf3a1c...2ebb). The manifest, SDKs and betting code are
unchanged; AdsRemovalSettings.areAdsDisabled()Z is still unique with the same six callers.
10.3.1 dropped (latest verified version only). Smoke-tested and decompile-checked 2026-10-17
(CLI, no -f: only areAdsDisabled changes, to return true). Emulator 2026-10-17 (stock control):
stock shows a Disney+ test banner, a bet365 test banner and an interstitial; patched shows
none and no gap; the bet365 "Match odds" widget stays; no crash in 2 cold starts.

2026-11-07: updated to 10.4.1 (Play build via gplaydl, versionCode 2260, same signer), all patches apply unchanged; smoke + CLI without -f.
Real-device check (Android 15, arm64), patched build: cold start, onboarding and the
favourites screen respond, no crash log.

2026-11-14 (10.4.1): added "Hide betting content" (off by default), "Disable telemetry" and a Disable ads
backstop; smoke + CLI without -f, runtime NOT_RUN (owner declined emulator run 2026-11-14). Anchors:
- Betting: UserSelfRestrictedHelperImpl (unobfuscated; pinned by class, name and descriptor, because a
  name-only match also hits the interface and UserSelfRestrictedHelperEmpty). The per-feature gate
  isUserBettingSelfRestrictionPassed(String) answers false for every key except the exempt non-betting
  ones (lsm_vote_widget, global_navigation, global_shocks, event_shocks, live_section_shocks,
  shocks_notifications, ls6); isAdultAndNotSelfRestricted() reads false (side effect: surveys hide too)
  and getBettingAdsHidden() reads true (no gambling ad targeting), so the app's own "betting ads" setting
  stays on even if switched off. OddsStateController, the odds toggles and getEnabledOverride are
  untouched. Known gaps: the ls6 key also covers the bet-builder game (its welcome-offer card stays), and
  global_navigation lets any betting tab in the nav bar through.
- Telemetry: UniversalAnalyticsImpl funnel (track, fireScreenViewEvent-*, updateIdentify-*, trackDeeplink,
  trackMSClarityEvent, trackScreen) returns early; FirebaseAnalyticsImpl.enable(Z), SegmentAnalytics.enable(ZZ),
  AmplitudeAnalytics.enableAnalytics(ZZ) and PermutiveAnalytics.enable(Z) get false arguments (enableAnalytics
  is left alone, it hands the Segment anonymous id to push); Firebase manifest switches via
  forceFirebaseManifestSwitches (analytics, Crashlytics, Sessions, Performance); AppsFlyerLib subclass
  start/logEvent/logSession/sendAdRevenue/sendAdImpression; com.microsoft.clarity.Clarity statics. FCM, Firebase
  Installations, XtremePush and AppsFlyer's updateServerUninstallToken stay.
- Ads: GMA_LOAD_HOOKS backstop (MobileAds.initialize untouched, no MAX in this APK) and every concrete
  BlazeIMA.enableAds / BlazeGAM.enableCustomNativeAds overload. Possible further step: BannerManagerImpl
  init/warmUp (left alone).

2026-12-24 (10.6, no AppTarget change, seen on the emulator): opt-in "Open on Favourites".

## Until 25 December 2026, from inside the entry

2026-11-22: updated to version 10.5.1 (versionCode 2280, same signer; APK from APKPure, signer matches,
Play still served 10.4.1). Smoke test passed; CLI 2.1.1 without -f applied every patch; whole-APK method diff: only the intended methods changed. Runtime not run.

2026-12-10: updated to 10.6 (versionCode 2304, Play, same signer); smoke test passed; CLI 2.1.1
without -f applied all 3 patches (output 561806DA99B98CC99166EA2EDC548AB54EC6B9F34E80701CF897D95150CAB060);
independent apply byte-identical, only the intended 55 methods changed. Runtime NOT_RUN.

2026-12-20 (10.6, no target change): new Disable nags (FeedbackPopupUseCase, LoginPromptPopupUseCase and
EducateUserPopupUseCase handlePopup, WhatsNewDialogExtKt.showWhatsNewMEVDialog and the sportsbook
SystemReviewFlowProvider.requestSystemReview return at once; tooltips, Language, Settings What's new, sync-app
and ecosystem dialogs stay) and Disable update prompts (ConfigSessionUseCase.isAppUpdateRequired: the
isTimeToShowUpdateDialog result is forced false, forced updates stay). Smoke test, real matcher (new fingerprints
OK-unique), CLI apply without -f and a stock-vs-patched comparison pass. Emulator: launches without a crash; the
gated prompt itself was not reached.

2026-12-23: Default team and competition tabs added (opt-in, build-time options). Smoke test, real
matcher and CLI apply pass; runtime NOT_RUN.

2026-12-24: updated to version 10.7 (versionCode 2322, same signer). Smoke test and real matcher pass; CLI
without -f applied the default patches and, in a second run, the opt-in ones too. Stock comparison of the
defaults: 58 methods in 28 classes, manifest unchanged. Opened on the emulator without a crash; the patched
features were not tried there.

## Newer notes

2026-12-26 (10.7, no AppTarget change): opt-in "Hide match tabs" for football (Line-ups, Stats, Timeline, Table, Draw,
Highlights). PillsMapper fills two lists, the row on the match page (needs two tabs) and the pages behind it; the chosen tabs
leave both right before its isEmpty() check, so no tab left is the app's own EmptyPills. SevOverviewFragment opens a tab by name in
two places, the tap handler and navigateByNavArgs; both skip a hidden tab. The reason this was parked in 10.6 (selected index
-1) does not hold in 10.7: the selected tab is only ever set to a tab of the list. The line-ups and timeline cards load their own
data and stay, their tap does nothing. Unit and smoke tests, CLI apply without -f (defaults and all opt-ins) and the stock
comparison pass. On the emulator the chosen tabs go, the row goes with one tab left, and a tap on a card of a hidden tab
does nothing.
