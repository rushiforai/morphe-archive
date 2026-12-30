# Podcast Republic

`com.podcast.podcasts`, `COMPATIBILITY_PODCASTREPUBLIC`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-05 against com.podcast.podcasts 9.17.0 (versionCode 260909124,
APKPure universal). The app code is partly obfuscated; all ads run through a
heavy mediation stack (GMA, AppLovin MAX, Meta Audience Network, InMobi, Vungle
strings, Pangle, Huawei), so "Disable ads" hooks those stable library surfaces
(initialize/init, every load/loadAd and the MAX terminal showAd overload).
No premium patch: the only ad-free path is Firebase invite referral state
(server-driven); no local purchase gate was found (no queryPurchases /
onPurchasesUpdated in app code).

2026-10-12: the real versionName carries a build suffix; the bare version made
Manager/CLI treat the patches as incompatible.

2026-10-14: Disable ads also neutralises the other MobileAds statics (rule 9).

2026-10-19: Disable ads now runs Castbox's mandatory hook set (same Castbox code base and
ad stack): the old "AdView" hook matched nothing and the MAX banners (MaxAdView loadAd x4 +
startAutoRefresh in its banner helpers, Explorer, Downloads) were unhooked.
AppLovinSdk.initialize is neutered (its listener only mutes and sets the user id); MaxAdView
kept GONE. Smoke-tested and CLI-verified (no -f, smali checked) on 9.17.0; not
runtime-tested.

2026-12-15: new "Disable telemetry" on 9.17.0-260909124 (held APK = target): Firebase
Analytics/Crashlytics/Sessions manifest switches forced in the bytecode (shared helper; no
Performance in this build), the app's event logger sinks (event, value event, screen,
screen time, setUserProperty; found by their bundle keys and shapes) return at once, and
Facebook app events are off (AppEventsLoggerImpl.logEvent funnel returns,
getAutoLogAppEventsEnabled false). The logger's first-launch/ad-free window methods stay
stock. Smoke test and real matcher (its own and the shared Facebook fingerprints) run on 9.17.0;
CLI 2.7.0 without -f applied it and the full comparison shows 11 changed methods = targets.
Runtime NOT_RUN.

## Until 25 December 2026, from inside the entry

2026-12-20 (9.17.0, no target change): new Disable rating prompts (the shared Castbox rater fingerprints plus
the automatic share dialog and pop-up of AudioSubPlayerActivity / FeedItemDetailSlidingDrawer) and Skip launch
splash screen (MainPresenter.checkLaunchSplashScreen, found by splash_display_interval / MainActivityPrefs /
prefSplashLastLaunchTime, answers false, so the ad-only FirstScreenAdsActivity is not started). Smoke test, real
matcher (new fingerprints OK-unique), CLI apply without -f and a stock-vs-patched comparison pass. Emulator: launches
without a crash; the gated prompt itself was not reached.

2026-12-24 (9.17.0): opt-in Let the screen turn off in the player: initKeepScreen (kept name, player_keep_screen_on) of the
two audio players sees its switch as off. Seen on the emulator in the online player.

## Newer notes
