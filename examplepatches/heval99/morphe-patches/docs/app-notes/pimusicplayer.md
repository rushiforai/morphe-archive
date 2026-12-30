# Pi Music Player

`com.Project100Pi.themusicplayer`, `COMPATIBILITY_PIMUSICPLAYER`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-09-29 against com.Project100Pi.themusicplayer 3.2.0.0_release_2
(versionCode 32001, APKPure universal). Premium state is a static boolean flag
in an R8-obfuscated holder class (`v7/g` here) next to a list X (corrected 2026-10-19:
X is the owned background-pack ids "1".."5", not a purchase list): a() = all five packs
owned, b() = flag && a() (the combo), and 32 reads in 25 classes use the flag directly.
Purchases (remove_ads / combo SKUs) set the flag via c(Z);
a temp-ad-free resetter clears it when the trial timestamp expires. The patch
forces a()/b() true, neuters the resetter and seeds the flag true in <clinit>,
so every consumer sees premium without touching Play Billing.
Ads run through AppLovin MAX mediation plus Google Mobile Ads, so "Disable ads"
hooks those stable library surfaces (until 2026-10-19: MobileAds.initialize overloads,
GMA loads, MaxInterstitialAd loadAd/showAd; see below).

2026-10-12 APK-finder audit: only distributed as a split bundle (APKMirror BUNDLE /
APKPure-Uptodown XAPK), so apkFileType is APKM; any "universal APK" note below is outdated.

2026-10-14: Disable ads also neutralises the other MobileAds statics (rule 9).

2026-10-19: Enable Premium also forces every sput-boolean to the flag to true: the
cold-start prefs loader (run from MyApplication.onCreate) stored the "isAdFree" pref into it
on every launch, overwriting the <clinit> seed, and c(Z) could clear it. The prefs-loader
write ("isAdFree" anchor) is required. Disable ads rewritten on mandatory hooks
(shared/misc/ads/MaxGmaAdHooks.kt): AppLovinSdk initialize/initializeSdk (the app's
initializeSdk listener only enables ad preloads), GMA BaseAdView/AdManagerAdView/AdLoader
and full-screen static loads, MAX MaxAdView loadAd/startAutoRefresh plus the full-screen
MAX loadAd/showAd; MaxAdView kept GONE. GMA RewardedAd.load reports an immediate failure so
the remove-ads sheet's "watch a video ad" spinner ends with the app's own error toast.
MobileAds statics are neutralised as a guard only (the app never calls initialize).
Smoke-tested and CLI-verified (no -f, smali checked) on 3.2.0.0_release_2; not
runtime-tested.

2026-10-25: updated to version 3.2.1.0_release_1 (versionCode 32101; APKPure XAPK merged,
same signer); PiMusicPlayerSmokeTest passes on patcher 2.0.0; anchors unchanged.

2026-11-11: updated to version 3.2.3.0_release_1 (versionCode 32301; Play arm64 build via
gplaydl, same signer); anchors unchanged; PiMusicPlayerSmokeTest passes.

2026-12-16: new Disable telemetry on 3.2.3.0_release_1 (same signer): the shared Firebase
switches for Analytics (deactivated/ad-ID reads in zzag), Crashlytics (unshrunk
DataCollectionArbiter, log-line search), Sessions (LocalOverrideSettings.getSessionEnabled)
and Performance (ConfigResolver collection reader); no other tracker in the dex.
PiMusicPlayerSmokeTest asserts each switch and the stock bodies; no Fingerprint declarations (matcher N/A);
CLI without -f and the full stock-vs-patched comparison (5 methods changed, manifest and resources
unchanged) verified; runtime NOT_RUN.

## Until 25 December 2026, from inside the entry

2026-12-23: "Disable update prompts" (the show_in_app_update switch answers false). Read in the 3.2.3.0 dex; smoke test, real matcher
and CLI apply pass; runtime NOT_RUN.

2026-12-24: updated to version 3.2.4.0_release_1 (versionCode 32401, same signer). Smoke test and real
matcher pass; CLI without -f applied the default patches. Stock comparison of the defaults: 98 methods in 24
classes, manifest unchanged. Opened on the emulator without a crash; the patched features were not tried
there.

## Newer notes

**2026-12-26.** The smoke test applies all patches of the app in one run (before: one run per patch).
