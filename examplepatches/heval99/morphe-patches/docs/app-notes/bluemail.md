# BlueMail

`me.bluemail.mail`, `COMPATIBILITY_BLUEMAIL`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-12 against me.bluemail.mail 2.2.408 (versionCode 47587, APKMirror bundle
merged, arm64-v8a + armeabi-v7a). Native K-9-based mail app (com.trtf.blue) with a React
Native + Hermes layer. Ads are Google Mobile Ads only, driven from JS through
react-native-google-mobile-ads; the native app code never calls GMA directly. "Disable ads"
hooks stable library API: MobileAds.initialize (the only overload R8 kept) and the
setAppMuted/setAppVolume/openDebugMenu calls that throw without init; every concrete
load/loadAd on BaseAdView, AdLoader, Interstitial/Rewarded/RewardedInterstitial/AppOpen and
AdManagerInterstitialAd; and the RN module's initialize(Promise)
(io.invertase.googlemobileads, kept for RN reflection) resolves an empty adapter list.
UMP consent is untouched. The premium/ad-free entitlement is server-side
(hasServerAdFreeEntitlement, verifyPurchaseWithProvider), not patched.
Not runtime-tested: the APK ships only ARM libs with extractNativeLibs=false, so even the
stock app dies at startup on the x86_64 emulator (libreactnative.so not found). Bytecode
verified only; the same GMA/RN design was runtime-checked on SmartWOD.

2026-11-07: updated to 2.2.424 (Play arm64 build via gplaydl, versionCode 48313, same signer), all patches apply unchanged; smoke + CLI without -f.
Real-device check (Android 15, arm64), patched build: cold start to the welcome screen
(no account), no crash log.

## Until 25 December 2026, from inside the entry

2026-11-11: updated to 2.2.426 (versionCode 48449): all fingerprints unique on the real matcher; smoke test passed.

2026-11-16: updated to version 2.2.432 (versionCode 48659, same signer); smoke test + CLI verified.

2026-11-20: updated to version 2.2.436 (versionCode 48765, same signer). Smoke test + CLI without -f + whole-APK method diff; runtime not run.

2026-11-27: updated to version 2.2.440 (versionCode 48923, same signer). Smoke test + CLI without -f done; runtime not run.

2026-12-03: updated to version 2.2.448 (versionCode 49135, Play arm64 split bundle merged, same signer). The RN initialize
fingerprint is OK-unique on the real matcher and every GMA overload count equals the smoke test's expectation (dexindex diff);
no new ad SDK. Smoke test and CLI without -f verified (15 changed methods, all intended); runtime not run.

2026-12-03: added Disable telemetry: Firebase Analytics + ad id, Crashlytics, Sessions and Performance forced off in the SDK
readers (forceFirebaseManifestSwitches, anchored on manifest-flag strings). No RN analytics/crashlytics module is bundled
(io.invertase.firebase has only the app preferences), so no Promise hooks; no other analytics SDK strings; mail sync/push untouched.
Smoke test (fresh) and CLI without -f verified; whole-APK method diff: 20 changed methods (15 ads, 5 telemetry), all
intended; runtime not run.

2026-12-07: updated to 2.2.450 (49225, Play arm64-v8a, same signer). BlueMailSmokeTest and CLI without -f verified; runtime NOT_RUN.

2026-12-11: updated to 2.2.454 (49395, Play arm64-v8a, same signer). BlueMailSmokeTest 1/0;
CLI 2/2 (output 594EE8F18818D08ED8B811E82312DC55B284DF9E4B27D3FDABBF4DE9C2013AC8); independent
verification PASS (byte-identical output); rc=0 without -f. Runtime NOT_RUN.

2026-12-14: updated to version 2.2.456 (versionCode 49517, Play merged, same signer). BlueMailSmokeTest passes,
real probe PASS, CLI 2.7.0 without -f applied both patches; full comparison 20/20 methods, none unintended;
independent semantic review PASS. Runtime NOT_RUN.

2026-12-20: "Clean tracking links" added (request board): Linking.openURL and react-native-inappbrowser's
open() clean the link with the Aqua Mail LinkCleaner before opening it. BlueMailLinksSmokeTest, real probe
(both OK-unique) and CLI 2.7.0 without -f (all three patches) pass. Runtime NOT_RUN: opening an email link
needs a signed-in mail account. Unproven: a target=_blank link the message WebView opens without telling the JS
side would bypass both hooks.

## Newer notes
