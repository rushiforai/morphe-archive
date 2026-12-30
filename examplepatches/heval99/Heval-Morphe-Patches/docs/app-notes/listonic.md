# Listonic

`com.l`, `COMPATIBILITY_LISTONIC`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Checked 2026-11-23 against Listonic 9.25.2 (versionCode 240092502; Google Play arm64-v8a split
set merged with APKEditor, unsigned). Signer of the original base split: CN=Listonic, cert
SHA-256 a466547928e0...a859d9b (agrees between Play and APKPure; there is no published developer
certificate to compare it with). Native Kotlin/Compose app, R8; no PairIP, Play Integrity or
root checks.
  - Disable ads: the app's own ad layer is Listonic's AdCompanion library
    (com.listonic.adcompanion.*, class names kept). AdCompanion.getLocks() holds a lock set;
    ListonicApplication.onCreate engages the PREMIUM lock (and REWARDED), and a collector
    releases PREMIUM only when RevenueCat reports no premium. While PREMIUM is held every ad
    type is filtered out of the display, fullscreen and text-ad paths. The release method is
    found by its shape (non-static (L)V that tests Set.contains with if-nez, then logs the
    lock event through AdCompanion.logEvent$AdCompanion_core) and returns at once, so the
    startup lock stays; the engage method is left alone. The PREMIUM lock blocks every ad type, rewarded ones included (the REWARDED lock blocks every format except REWARDED), so a "watch an ad to earn" offer (the RewardedAdOffer composable) may still show but its ad never loads.
    AdProviderRegistry.initializeEager (kept name) only warms provider init up in launched
    coroutines (AppLovin MAX, next-gen Google Mobile Ads, Amazon APS); every real load calls
    AdProviderCore.ensureInitialized itself, so skipping it hangs nothing and no ad SDK or
    its network traffic starts. The AppConfiguration constructor (toString holds
    "AppConfiguration(theme=") gets isAdsEnabled forced to false: the only reader feeds the
    BottomAdBanner composable's "hidden" flag, so the bottom banner slot is not reserved.
  - Enable Premium: not shipped. Entitlement is RevenueCat CustomerInfo cached in DataStore,
    which RevenueCat validates against its server, so the gate is server-side.
  - Disable telemetry (2026-11-24): no manifest edit (rule 12), the values are forced in the SDKs:
    Firebase Analytics (deactivated, adid off), Crashlytics, Sessions and Performance through the
    shared helper; the TikTok Business SDK wrapper (start, beginTracking, track, setConsent);
    the AdShift attribution wrapper (initialize, start, stop, handleAppLinkIntent; the device id
    reads null, which its one caller checks; the app's deep-link callback is a no-op default, so
    app links still open normally); Microsoft Clarity (both initialize overloads return FALSE,
    sendCustomEvent false, setCurrentScreenName FALSE); Gemius (GemiusSdk.init,
    AudienceEvent.sendEvent); Facebook SDK auto-logged events and advertiser id off (it stays for
    login). Anchors: kept app wrapper and library class names plus the Firebase key strings.
    Deliberately left: push (Firebase Messaging), consent/UMP, RevenueCat purchases, the AdShift
    ActivityTrackerInitializer (androidx.startup entry; only tracks the current activity locally,
    no traffic once AdShift is never initialised) and PromotionsEventWorker (first-party promotion
    view/click events posted to Listonic's own API; its Result type is obfuscated, so not hooked).
Smoke-tested and bytecode-verified; NOT run on a device.

2026-12-20 (9.27.1): added Disable rating prompts, Disable update prompts, Disable in-app messages, Hide partner
offers, Hide Premium offers, Hide Premium buttons / Broccoli coins / Assistant suggestions (opt-in), Remove
unneeded permissions, Remove location access (opt-in); Disable ads now also skips ConsentFlowManager.showIfNeeded
(the ad-partner consent form). ListonicSmokeTest PASS; FingerprintProbe 32/34 OK-unique (the 2 others are
intentional multi-matches read with matchAll). CLI 2.7.0 without -f + full comparison: exactly the target methods,
15 permission entries removed. Runtime on morphe-test (all opt-ins on): no ad-partner consent form, no Buy premium
button or coin counter, the 13 permissions gone, list created, no crash through onboarding and the item picker.

## Until 25 December 2026, from inside the entry

2026-12-07: updated to 9.26.0 (240092600, Play arm64-v8a, same signer). AdProviderRegistry.initializeEager is optional now; the lock/banner hooks still block ads. ListonicSmokeTest and CLI without -f verified; runtime NOT_RUN.

2026-12-11: updated to 9.26.1 (240092601, Play arm64-v8a, same signer). ListonicSmokeTest 1/0;
CLI 2.1.1 without -f applied both (output F4EAEBFD353B1032F425EFC8901DEC048E6D057AB7A45904EFBE4DFC4274C3A1);
independent verification PASS (byte-identical output). Runtime NOT_RUN.

2026-12-14: updated to version 9.27.0 (versionCode 240092700, Play merged, same signer). The eager ad-SDK warm-up
is initializeEager$AdCompanion_core now (Kotlin name mangling); since 9.26.0 the optional step had silently
matched nothing, so the warm-up still started. The fingerprint now accepts both names and the step is required.
ListonicSmokeTest passes (asserts the warm-up returns early), real probe PASS, CLI 2.7.0 without -f applied
both patches; after the fix CLI 2.7.0 without -f + full comparison: 25/25 methods changed as intended (the 24
earlier ones plus initializeEager$AdCompanion_core), none unintended; independent semantic review of the rest. Runtime NOT_RUN.

2026-12-17: updated to version 9.27.1 (versionCode 240092701, Google Play merged, same signer). ListonicSmokeTest PASS, FingerprintProbe
19/19 OK-unique, CLI 2.7.0 without -f applied both patches; full comparison: 25 methods changed, the same 25 as on 9.27.0 (R8 renames
only, identical instruction counts), manifest unchanged, only the baseline profiles differ; semantic review done. Runtime NOT_RUN.

## Newer notes

**2026-12-26.** Description texts corrected (patch interaction audit), no code change.
