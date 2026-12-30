# Castbox

`fm.castbox.audiobook.radio.podcast`, `COMPATIBILITY_CASTBOX`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-05 against fm.castbox.audiobook.radio.podcast 11.26.1
(versionCode 260915290, APKPure universal). App code is not obfuscated. All ads
run through a heavy mediation stack (GMA, AppLovin MAX, Meta Audience Network,
InMobi, Vungle strings, Pangle, Huawei), so "Disable ads" hooks those stable
library surfaces (initialize/init, every load/loadAd and the MAX terminal
showAd overload).
No premium patch: premium reads server-synced vip lists (UserProperties filled
from the account backend) and local purchases are RSA-verified in
BillingRepository, so there is no client-side gate to force.

2026-10-12 APK-finder audit: only distributed as a split bundle (APKMirror BUNDLE /
APKPure-Uptodown XAPK), so apkFileType is APKM.

2026-10-12: the real versionName carries a build suffix; the bare version made
Manager/CLI treat the patches as incompatible.

2026-10-14: Disable ads also neutralises the other MobileAds statics (rule 9).

2026-10-19: Disable ads rewritten on mandatory hooks (shared/misc/ads/MaxGmaAdHooks.kt,
shared with Podcast Republic). The old "AdView" hook matched nothing (loadAd lives on
BaseAdView / AdManagerAdView) and the app's own AppLovin MAX banners/MRECs (MaxAdView
loadAd + startAutoRefresh) were never hooked. Now: AppLovinSdk.initialize (app-called; its
listener only mutes), Meta AN initialize, InMobi init, MobileAds statics (initialize
required, rule 9), GMA BaseAdView/AdManagerAdView/AdLoader loads plus the interstitial,
rewarded, rewarded-interstitial and app-open static loads, MAX MaxAdView
loadAd/startAutoRefresh, MaxInterstitialAd/MaxRewardedAd/MaxAppOpenAd loadAd+showAd and
MaxNativeAdLoader.loadAd; every MaxAdView is kept GONE (setVisibility override + every
constructor). Smoke-tested and CLI-verified (no -f, smali checked) on 11.26.1; not
runtime-tested.

2026-10-25: updated to version 11.27.0-261014339 (versionCode 261014339; APKPure XAPK merged,
same signer); CastboxSmokeTest passes on patcher 2.0.0; anchors unchanged.

2026-12-15: new "Disable telemetry" on 11.27.0-261014339 (held APK = target): Firebase
Analytics/Crashlytics/Sessions/Performance manifest switches forced in the bytecode (shared
helper), the app's event logger's two sinks (Firebase + Facebook bundles; found by
"extend_session"/"item_category"/"fb_content_type" and their shapes) and
CastBoxEventLogger.setUserProperty return at once, and Facebook app events are off
(AppEventsLoggerImpl.logEvent funnel returns, getAutoLogAppEventsEnabled false). Adjust's
wrapper is empty; the app's Remote Config event blocker is untouched. Smoke test and real
matcher run on 11.27.0; CLI 2.7.0 without -f applied it and the full comparison shows 10 changed
methods = targets. Runtime NOT_RUN.

## Until 25 December 2026, from inside the entry

2026-12-20 (11.27.0, no target change): new Disable rating prompts (the app rater's gate, the one Z method
holding rater_show_time / rater_last_rate / rater_remind_times, answers false and its dialog returns at once;
Play in-app review is only reached from that dialog). Fingerprints shared with Podcast Republic. Smoke test, real
matcher (new fingerprints OK-unique), CLI apply without -f and a stock-vs-patched comparison pass. Runtime NOT_RUN:
the 11.27.0 fixture is an armeabi-v7a-only merge the emulator cannot install.

2026-12-23: opt-in "Hide Community tab" (the bar button only; the page stays, pages are counted by position). Read in the
11.27.0 dex; whether the other buttons fill the gap is unknown; smoke test, real matcher
and CLI apply pass; runtime NOT_RUN.

2026-12-24: opt-in Let the screen turn off in the player: CastboxNewPlayerActivity.onCreate sees the remote
player_keep_screen_on switch as off and onStart adds no flag; video keeps its own. smoke, matcher, CLI apply and stock comparison; runtime NOT_RUN (the app does not run on the emulator).

## Newer notes
