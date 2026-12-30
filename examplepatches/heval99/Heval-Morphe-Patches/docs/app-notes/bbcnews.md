# BBC News

`bbc.mobile.news.ww`, `COMPATIBILITY_BBCNEWS`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-28 against bbc.mobile.news.ww 2026.9.1 (versionCode 10007111, APKPure XAPK
merged with APKEditor, armeabi-v7a only; signer O=BBC Worldwide Limited, C=GB, cert SHA-256
fd76b3b8...65dc7). React Native app (13.5 MB assets/index.android.bundle), 12 dex, 540k
methods, Play Billing, Play Integrity and a large analytics stack (AppsFlyer, Firebase,
Comscore, Permutive, Optimizely). No premium tier: the only "subscribe" strings are Urban
Airship notification topics, and there is no Pro/premium UI, so an Enable Premium patch has
nothing to unlock. Ads are Google Mobile Ads only (all eight load entry points present, no
AppLovin MAX classes): Disable ads neuters every GMA load with the shared hooks and leaves
MobileAds.initialize alone, because the React Native module awaits it and the next-gen
statics throw without it. The JS side already handles a failed (no-fill) load. Bytecode-only
verification: the APKPure bundle is armeabi-v7a and the x86_64 AVD cannot install it.

2026-11-12: updated to version 2026.10.0 (versionCode 10007113; Google Play arm64 merged
bundle, same signer). Disable ads uses only the Google Mobile Ads library hooks (no
fingerprints); the smoke test and a CLI patch run (no -f) confirm all eight load entry points
are neutered. Bytecode only, no runtime check.

2026-11-16: added Spoof signature (issue #164, notifications do not work). Push is Urban Airship
over FCM; Firebase Installations and Remote Config send the app's signing-certificate SHA-1 as
X-Android-Cert, and the re-signed build most likely gets 403 API_KEY_ANDROID_APP_BLOCKED, so
FcmPushProvider never receives a token. The shared builder routes every getPackageInfo call
through the signature extension with the original BBC Worldwide cert (SHA-256 fd76b3b8...065dc7,
matches the signatures hash above). Cause analysis is static; runtime is NOT_RUN (no owner-approved
emulator run).

2026-11-27: updated to version 2026.11.0 (versionCode 10007114, same signer). R8 now renames and
inlines the Google Mobile Ads SDK (BaseAdView, AdLoader, InterstitialAd, RewardedAd,
RewardedInterstitialAd and AppOpenAd are gone by name), so Disable ads anchors on the kept
AdManagerAdView (its superclass is BaseAdView, loadAd) and on the react-native-google-mobile-ads
modules ReactNativeGoogleMobileAdsFullScreenAdModule.load and ReactNativeGoogleMobileAdsNativeModule.load,
which report no-fill to JS. Smoke test and CLI patch (no -f) checked; bytecode only, no runtime check.

2026-12-15: added Disable telemetry on the same 2026.11.0 (held APK = target). It cuts the React
Native bridge modules, which keep their names: AnalyticsManager (BBC Echo/ATI and comScore view
events) initialise, initialiseEcho, trackViewEvent, trackUserAction and setComscoreceUserConsent
return at once, so Echo and its AppsFlyer/comScore delegates never start; Chartbeat setupTracker,
trackView, userLeftView and stopTracker return; PermutiveModule.startSDK returns and every bridge
method reaching the Permutive SDK resolves its promise (getCohorts an empty array, the rest null);
RNAppsFlyerModule startSdk/logAdRevenue return, initSdkWithCallBack/logEvent call the success
callback with "Success" and initSdkWithPromise/logEventWithPromise resolve "Success" (no promise or
callback left unsettled). comScore's start is the R8-renamed lifecycle onActivityResumed(Activity)
calling com.comscore.Analytics.start (ComscoreStartFingerprint), which returns at once. Firebase
Analytics, Crashlytics and Sessions are forced off with the shared switches (no Performance) and
the RN Crashlytics sendUnsentReports returns. Piano, FedIdManager, Airship and the consent modules
are untouched. BbcNewsSmokeTest asserts every step with stock-register checks; real matcher
OK-unique. CLI 2.7.0 without -f applied it; the full stock-vs-patched comparison shows 32 changed
methods, all of them targets, each Promise/Callback settled once. Runtime NOT_RUN.

2026-12-20 (2026.12.0): added Disable rating prompts (React Native AppRatingManager.requestInAppReview returns
at once). BbcNewsSmokeTest PASS; FingerprintProbe 2/2 OK-unique; CLI without -f + full comparison (1 method).
Runtime NOT_RUN: the fixture is the base split without lib/arm64, so even stock stops on libreactnative.so.

## Until 25 December 2026, from inside the entry

2026-12-17 updated to 2026.12.0 (10007115): smoke test PASS; CLI 2.7.0 without -f; full comparison shows the Spoof signature call swaps and the ad and telemetry hooks only. Runtime NOT_RUN.

## Newer notes
