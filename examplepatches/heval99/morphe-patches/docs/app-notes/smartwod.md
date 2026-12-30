# SmartWOD Timer

`net.smartwod.timer`, `COMPATIBILITY_SMARTWOD`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Superseded 2026-12-03: the hooks and the "Enable Premium" description below are the 1.46.9 state;
1.48.3 ships Disable ads (RN module surface) + Disable telemetry only, see the target notes.

Verified 2026-10-12 against net.smartwod.timer 1.46.9 (versionCode 10000399, APKMirror
bundle merged, all four ABIs). React Native + Hermes; no PairIP or packer. Ads are Google
Mobile Ads 23.6.0 only, driven from JS through react-native-google-mobile-ads. "Disable
ads" hooks stable library API: MobileAds.initialize (both overloads), startPreload and the
setAppMuted/setAppVolume/openDebugMenu calls that throw without init; every concrete
load/loadAd/loadAds on BaseAdView, AdLoader, Interstitial/Rewarded/RewardedInterstitial/
AppOpen and the AdManager variants; and the RN module's initialize(Promise)
(io.invertase.googlemobileads, kept for RN reflection) resolves an empty adapter list.

UMP consent is untouched. Premium (2026-10-12): the Hermes JS decides it from
react-native-iap's getAvailableItemsByType("inapp"/"subs") results and only checks each
entry's productId (no state/signature/token/server check), revoking premium whenever the
product is missing. "Enable Premium" hooks RNIapModule.getAvailableItemsByType (class and
@ReactMethod name kept for RN reflection) to call the smartwod extension, which resolves
net.smartwod.timer.premium.lifetime (Premium+) and inapp.adfree as acknowledged purchases
("subs" stays empty) without touching Play Billing. The JS only runs that check after
initConnection succeeds, which needs Play Services and a reachable Play Store; that path
is left unpatched.

Runtime 2026-10-12 (Play-certified API 35 emulator): patched app starts cleanly, drawer
shows "Premium+ / Lifetime", MIX unlocked, no banner on the AMRAP screen (stock shows a
filled banner + paywall); no crashes or JS errors.

2026-12-22: updated to version 1.48.6 (versionCode 10000420, Play, same signer), no patch code changed.
SmartWodSmokeTest PASS, CLI 2.7.0 --validate without -f applied both patches, full comparison: 15 changed
methods. Runtime NOT_RUN.

## Until 25 December 2026, from inside the entry

2026-11-03: updated to 1.47.1 (versionCode 10000403, Play arm64 build via gplaydl, same
Play signer), both patches apply unchanged; smoke + CLI without -f. Its newer GMA has one
AppOpenAd.load overload instead of three (the patch already neuters every overload; only
the smoke test's expected count changed).

2026-12-03: "Disable ads" re-anchored for 1.48.3 (versionCode 10000419, same signer),
where R8 renames the Google Mobile Ads SDK classes (MobileAds statics, AdLoader,
InterstitialAd, ... lose their com.google.android.gms.ads names). The patch now hooks
the react-native-google-mobile-ads module surface (io.invertase.googlemobileads, kept
for RN reflection): initialize(Promise) resolves, the shared full-screen module's
load() sends the library's own "error" ad event and show() rejects, native load()
rejects, banner requestAd() returns, and the MobileAds-forwarding setters settle.

2026-12-03: target moved to 1.48.3. Enable Premium (and its smartwod extension) was
dropped: 1.48.3 replaced react-native-iap with RevenueCat, so the old anchor has no
successor. The RevenueCat entitlement investigation was stopped by the safety filter and
not completed; the owner (2026-12-03, "you decide") chose to ship 1.48.3 with Disable ads
+ Disable telemetry only, so the billing path is untouched because the work was not
finished, not because that is a design choice. Smoke test (fresh, 2026-12-03) + CLI
without -f + whole-APK method diff verified; runtime not run. New "Disable telemetry":
Firebase Analytics (+ ad ID), Crashlytics and Sessions are forced off through the shared
Firebase switches (library strings as anchors; the io.invertase analytics/crashlytics RN
modules sit on those SDKs, so their promises still resolve; the RN Crashlytics
sendUnsentReports() returns early so queued reports are never uploaded); Firebase Performance is not
bundled; RevenueCat's own reporting is the billing path and is left alone. Runtime NOT run.

## Newer notes
