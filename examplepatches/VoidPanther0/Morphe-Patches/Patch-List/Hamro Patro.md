# Hamro Patro

- Package: `com.hamropatro` (Google Play ID is the same)
- Analyzed version: 10.7.34 (1234)
- minSdk 24, targetSdk 35
- Distribution: XAPK (base + ABI/density splits)
- Type: Flutter app - most application logic is AOT Dart in `libapp.so`; the patches below only reach the Android/plugin shell
- High-security: yes (Hamro Pay wallet and forex features). The Play Integrity verdict and subscription state are server-side.

## Patches

| Patch | Target | Hook | Status |
|---|---|---|---|
| Disable ads | `Lac;->b(Lcom/hamropatro/library/ads/request/AdRequest;Lokhttp3/Response;)Lcom/hamropatro/library/ads/request/AdResponse;` | force the `isEmpty()` result so the existing branch returns `NOCREATIVES` | implemented |
| Disable all ad placements | `Lcom/hamropatro/library/nativeads/HamroAdsPlacements;->getAdString(Ljava/lang/String;)Ljava/lang/String;` | `returnEarly("")` | implemented |
| Close interstitial ad activity | `Lcom/hamropatro/library/ads/interstitial/InterstitialAdActivity;->onCreate(Landroid/os/Bundle;)V` | `finish()` + `return-void` after `invoke-super` | implemented |
| Close roadblock ad activity | `Lcom/hamropatro/library/ads/interstitial/RoadblockAdActivity;->onCreate(Landroid/os/Bundle;)V` | `finish()` + `return-void` at method start | implemented |
| Drop Firebase Analytics events | `Lcom/google/firebase/analytics/FirebaseAnalytics;->a(Landroid/os/Bundle;Ljava/lang/String;)V` | `returnEarly()` | implemented |
| Disable legacy Google Analytics hits | `Lcom/google/android/gms/analytics/Tracker;->send(Ljava/util/Map;)V` | `returnEarly()` | implemented |
| Bypass update prompt | `Lcom/hamropatro/activities/ParseDeepLinkActivity;->e0()V` | parsed `amv` version -> `0` before the `if-le` | implemented |
| Skip onboarding | `Lcom/hamropatro/onBoarding/OnboardingActivity;->onCreate(Landroid/os/Bundle;)V` | `IsFirstTimeLaunch` result -> `0` | implemented |
| Disable app data backup | `AndroidManifest.xml` | `android:allowBackup=false` | implemented |
| Hide profileable flag | `AndroidManifest.xml` | remove `<profileable>` | implemented |
| Unexport splash activity | `AndroidManifest.xml` | `SplashActivity exported=false` | implemented |
| Unexport live activity | `AndroidManifest.xml` | `LiveActivitySingle exported=false` | implemented |

## Not implemented (needs device verification)

| Candidate | Why deferred |
|---|---|
| Remove AppLovin init provider | SDK may lazily initialise anyway; must be checked on a device |
| Remove Unity Ads initializer metadata | Effect unverified |
| Remove Moloco startup metadata | Effect unverified |
| Disable cleartext traffic | May break http media/PDF loading |

## Not patchable

| Candidate | Why |
|---|---|
| Premium / subscription | Server-side `UserMembership` protobuf; no local premium flag |
| Play Integrity | Verdict evaluated server-side; only the client token fetch is in dex |
| Root / emulator gate | Dex checks only feed Crashlytics metadata; real gates are in Dart or absent |
| SSL pinning | None in dex or network security config; any Dart pinning lives in `libapp.so` |
| Rate-us dialog | No app-owned reference to `rate_application`; prompt is in Dart |

## Notes

- The ad patches only cover Hamro Patro's own fulfilment path and placement table. Mediation SDKs bundled in the app (AdMob, AppLovin, Unity Ads, Pangle, InMobi, and others) can still show their own ads.
- `Disable ads` also stops rewarded creatives. `Disable all ad placements` also stops ad-for-content and rewarded flows.
- `Close roadblock ad activity` may leave content locked when a roadblock gates it. Verify on a device.
- All patches are optional (default off) because the app is finance-adjacent and some patches change behaviour users rely on.
