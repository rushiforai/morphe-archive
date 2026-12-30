# Flat Equalizer

`com.jazibkhan.equalizer`, `COMPATIBILITY_FLATEQUALIZER`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-11-29 on Flat Equalizer - Bass Booster 6.3.5.8 (versionCode 355, merged Play split
set, arm64-v8a; signer is Play app signing, CN=Android). The app bundles zipoapps PremiumHelper
5.2.1 (R8-merged; names rotate, so every anchor is a string or a method shape).
  - Enable Premium: PremiumHelper's local entitlement flag (the one ()Z among the methods that
    mention "has_active_purchase"; it reads the "premium_helper_data" preference) returns true.
    The 23 readers (menu, settings, the foreground service that otherwise resets bass boost and
    loudness limits, ad gates, relaunch/onboarding offers, consent) follow it, and the billing
    state flow is re-seeded from it after every refresh. The stored purchase details stay null,
    which every reader of them null-checks (checked: Toto register, push service, debug dump,
    billing refresh, analytics). Premium here is entirely client-side.
  - Disable ads: PremiumHelper's ad-type gate (the Z method taking the ad type enum, holding
    "PH_ALLOWED_AD_TYPES") answers false, so banner, interstitial and rewarded (AppLovin MAX and
    GMA behind it) end through the app's own "forbidden" result without starting a load; the
    banner's reserved height (private ()I calling the premium getter) is 0 and its flow collector
    (emit with Boolean.booleanValue and setVisibility) takes the premium branch, so no shimmer
    strip stays. The splash waits up to 10 s for a first interstitial by default
    (prevent_ad_fraud and wait_first_interstitial_on_ad_fraud default true), so that wait helper
    (the (long, continuation) call after the "Ad-fraud: Waiting for Interstitial Ad" log) returns
    null at once, as it does on timeout. That helper is the shared full-screen-ad wait, not
    splash-only; its other caller, the interstitial show path, is built only after the
    ad-type gate, so it is unreachable. MobileAds and AppLovin initialisation are left alone
    because startup awaits them. Works without Premium.
  - Disable telemetry: forceFirebaseManifestSwitches (Analytics, Crashlytics, Sessions; no
    Performance). The analytics-user-id suspend entry (stock waits up to 120 s once for Firebase,
    then falls back to a saved UUID) reads the saved "app_instance_id" from the PremiumHelper
    preferences, creates and saves a UUID when there is none, and returns it, so the id is stable
    and the Firebase instance id stays out of Toto and analytics; the two field references come
    from the coroutine that reads the same key. Singular is neutered. Left untouched: Toto
    (PremiumHelper's own config, purchase and push-token backend: it fetches remote config and
    registers purchases, so cutting it could change ad and premium behaviour; it now only gets
    the stable local id), the Facebook SDK (the app only forwards its deferred app link as a
    Firebase event, which the analytics switch already drops; its own app-events setup was not
    researched), and the Yandex Ads SDK's AppMetrica reporter (it lives inside an ad mediation
    adapter that never loads, because Disable ads blocks every load). Runtime NOT_RUN.
  - Not done: Disable nags (the consent form and relaunch offers need Premium to go; no
    separate clean anchor was verified).

## Newer notes
