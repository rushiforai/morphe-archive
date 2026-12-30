# BoxBox

`club.boxbox.android`, `COMPATIBILITY_BOXBOX`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-09-18 against club.boxbox.android 5.4.9 (versionCode 251, the current
APKMirror build) from APKMirror. The telemetry and interstitial patches used to call
returnEarly() on the first fingerprint match only - on 5.4.9 that hit an abstract
AppsFlyer declaration (patcher NPE) and the overridden showAd overload, leaving the
terminal showAd(String, String, Activity) alive. Both now patch every concrete match
by class scan; bytecode-verified in BoxBoxSmokeTest.

Verified 2026-10-07 against 5.4.16 (versionCode 260, APKPure XAPK merged, arm64 only).
A decompile check found two silent no-ops, present since 5.4.9: Enable Premium's
"block launchBillingFlow" step matched nothing (no method returns BillingResult in
either build) and was removed - EntitlementInfo.isActive() alone is the gate; and
FirebaseAnalytics has no logEvent left (R8 inlines it into the app's call sites), so
Disable telemetry now neuters the measurement service's
logEvent(String, String, Bundle, Z, Z, J) on both AppMeasurementDynamiteService and the
R8-renamed Binder proxy (mandatory anchor on the service). The ads patch, the AppsFlyer
and Crashlytics branches apply unchanged; BoxBoxSmokeTest passes on 5.4.9 and 5.4.16.

Runtime check 2026-10-08 (emulator, 5.4.16): app runs without crashes, but "Get Pro"
upsells still show and RevenueCat logs "Entitlement missing; keeping existing plan" -
Enable Premium is NOT confirmed working at runtime (bytecode change only).

Re-anchored 2026-10-13 for 5.4.17 (versionCode 261, merged universal), which replaced
AppLovin with Google Mobile Ads. Disable ads now forces AppConfigModel.isAdsEnabled to
false in its constructor (class found by its data-class toString "AppConfigModel(" +
", isAdsEnabled="; Boolean from 5.4.16, primitive boolean in 5.4.9) - every placement
checks "plan == Free && isAdsEnabled" - plus optional GMA hooks (MobileAds init, the
static full-screen load with "AdRequest cannot be null.", BaseAdView.loadAd with "#008")
and the optional AppLovin MaxInterstitialAd no-op. Enable Premium never worked for
never-subscribed accounts: the app reads entitlements["Pro_Android"], which is null (not
inactive) for them, so forcing EntitlementInfo.isActive() left the plan on Free. It now
forces the plan enum (enum <clinit> "Free"/"Pro") to Pro where PlanDataStore (<clinit>
"plans_data_store"/"plan_type") decodes the cached ordinal via entries.get(I) (all three
versions), and in 5.4.17's static plan-returning store methods (live RevenueCat check and
cache read). BoxBoxSmokeTest passes on 5.4.9 (APKMirror bundle, re-downloaded),
5.4.16 and 5.4.17; CLI-patched and decompile-checked on 5.4.16 and 5.4.17. Emulator
(5.4.17, logged out): the "AD" promo card and the Standings ad slot are gone with no
gap and AdMob never initializes; "Get Pro" and the paywall are gone, a Pro-locked widget
shows "Add" instead of "Unlock" and the app logs plan Pro; no crashes. The "PRO" labels
in the widget list stay. Signed-in features were not tried; server-side
UserProfiles.isPro is untouched.

2026-10-14: Disable ads also neutralises the other MobileAds statics (rule 9).

2026-10-19: older targets 5.4.9, 5.4.16 dropped (latest version only, owner); BoxBoxSmokeTest
runs against 5.4.17.

2026-10-25: updated to version 5.4.18 (versionCode 262; APKPure XAPK merged, arm64-v8a, same
signer); BoxBoxSmokeTest passes on patcher 2.0.0 after one fix. R8 moved the inlined
MobileAds.initialize out of MobileAds (which now only has setPlugin and stop) into the app's
consent-gated ad init helper, a static-only class whose "can request ads" flow starts false,
so Disable ads step 3 now also returns early from every static void carrying the SDK's
"Initializing on calling thread" log (InlinedMobileAdsInitFingerprint) to keep GMA
uninitialised as on 5.4.17; the helper's privacy-options flow then also stays false.
FullScreenAdLoadFingerprint now anchors on the SDK's "Context cannot be null." and "#008" main
thread checks: R8 dropped "AdRequest cannot be null." from the RewardedAd, RewardedInterstitialAd
and AppOpenAd loads (reached only from GMA's ad inspector test handler), so all four
full-screen loads return early, mandatory when GMA is bundled. The other anchors are
unchanged. Emulator vs stock (5.4.18, before the full-screen load re-anchor): starts, no
ads, Pro unlocked, the "Ad privacy choices" row is gone (expected: the privacy-options flow
stays false); ad loads after consent not tried. The rewarded, rewarded-interstitial and
app-open load hooks are verified in bytecode only (CLI, 19 methods changed).

## Until 25 December 2026, from inside the entry

2026-11-16: updated to version 5.4.19 (versionCode 263, same signer); smoke test + CLI verified.

2026-12-07: updated to 5.4.21 (265, Play arm64-v8a, same signer). BoxBoxSmokeTest passed;
CLI without -f applied Disable ads, Disable telemetry and Enable Premium; runtime NOT_RUN.

## Newer notes
