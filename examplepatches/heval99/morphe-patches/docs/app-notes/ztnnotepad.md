# #Notepad

`com.ztnstudio.notepad`, `COMPATIBILITY_ZTNNOTEPAD`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-07 against com.ztnstudio.notepad 5.4.3.19019 (versionCode 19019,
APKPure split bundle merged). App classes keep their names, methods are R8-renamed.
Premium: every gate reads UserPremiumData's premium getter (b() here, found by shape)
and some also BuyAdFreePreferenceHelper's "isPurchased" getter. Ads: the bundled
Calldorado SDK (in-app ad manager started unconditionally, plus the after-call screen);
its public start/startInAppAdManager entry points are neutralised. RevenueCat + Play
Billing handle purchases. No PairIP.

2026-10-25: 5.4.4.19080 (versionCode 19080, APKPure, same signer) NOT adopted: it drops the
Calldorado core SDK (no com.calldorado.Calldorado class, so Disable ads fails loudly). Ads now
run through Appvestor's ad SDK (com.appvestor.adssdk AvAds: AppLovin MAX + Google Mobile Ads),
started with the appvestor data partners from the app's ThirdPartyManager; only Calldorado's
lookup/opt-in/in-app-update modules remain. Disable ads needs new research and a runtime check.

2026-12-16: Disable telemetry added on 5.4.4.19080 (same APK and signer): Firebase Analytics,
Crashlytics and Sessions manifest switches forced (shared helper; no Performance); the app's Meta
logging setup (log line "Initialised (isLoggingEnabled=", (Application)V) and event sender ("Logging
Meta event: ") return at once, so the Facebook SDK (manifest auto-init off) never initialises; and
every Appvestor stats/billing-stats setup and dispatch void (kept public names) returns at once.
ZtnNotepadSmokeTest; matcher/CLI/runtime state in docs/patch-candidates.md (round 4).

2026-12-24 (no AppTarget change): "Themed icon" adds the monochrome layer to the app icon. smoke, matcher, CLI apply and stock comparison.

## Newer notes
