# WeatherPro patches: technical notes

Tested: **WeatherPro 5.6.14 (versionCode 897)**, package `com.mg.android` (MeteoGroup). Input is
the universal APKM bundle from apkmirror.com (4 ABIs, 7 densities, 24 languages).

| Item | Value |
|---|---|
| Signer certificate SHA-256 | `210551a173e1ed05c45c468e81eb11209a84c26077e803c9b5e38512b4ddff67` |
| Code | Kotlin; the app's own classes keep their names (`com.mg.android.*`), libraries are obfuscated |
| Ad SDKs | Google AdMob (banner under the home screen, ad cards), Taboola (feed card), Google UMP for consent |
| Trackers | Microsoft Clarity (session recording, started when the remote config says so), Firebase Analytics / Crashlytics / Performance / Sessions, Teragence (network and location measurements; its `MetricsService` is exported) |

## Patches

| Patch | Source | How | Tested |
|---|---|---|---|
| Remove ads | `weatherpro/ad/RemoveAdsPatch.kt` | `UserSettings.getIsAdsFreeUser()` returns true: the app checks it before the banner, the ad cards and the UMP form (premium features stay locked). `ApplicationStarter.initTaboola()`, called for everyone, returns at once. `MobileAdsInitProvider` is removed; WebView ad hosts are blocked. | Emulator, fresh install: no banner, no ad card, no consent form. |
| Disable analytics and tracking | `weatherpro/misc/privacy/DisableTrackingPatch.kt` | `ApplicationStarter.setupClaritySDK()` returns at once. Firebase manifest flags (`FIREBASE_PRIVACY_FLAGS`), Teragence services, Clarity upload job and AppMeasurement components removed, ad ID permissions removed, WebView tracker hosts blocked. | Emulator: app runs, no Clarity or Teragence log lines. |
| Hide Go Premium promotions | `weatherpro/layout/HidePremiumPromotionsPatch.kt` | `OnboardingActivity.replaceFragment(Fragment)` calls `startMainActivity(false)` (what "Not yet" does) instead of showing `OnboardingFragmentGoPremium`. `HomeFragmentPresenter.shouldShowPromotions(PromotionObject)` returns false (server promotion cards). The Go Premium screen still opens from "Premium Status" and locked features. | Emulator, fresh install: the welcome pages end on the home screen. |
| Skip welcome pages | `weatherpro/layout/SkipWelcomePagesPatch.kt` | In `initFragmentParamsAndView` of `OnboardingFragmentWelcome` and `OnboardingFragmentNewInterface`: the page's root view is made invisible at the start, and its button is clicked (`performClick()`) right after `setOnClickListener`. The app still decides the next page (location pages on a first launch). | Emulator, fresh install, screen recording at 10 fps: neither page is ever drawn. |

## After an app update

Every class and method the patches use is listed in
[`weatherpro/shared/AppClasses.kt`](../patches/src/main/kotlin/app/smtgpm/patches/weatherpro/shared/AppClasses.kt),
with the shared code in `patches/shared/`. A patch that cannot find its target stops with a
message naming it (`PatchException`), it never patches something else.

1. Patch the new APKM with all patches. If one fails, decode the base APK
   (`apktool d base.apk`) and look for the name from the message in `smali*/com/mg/android/`.
2. Update the name in `AppClasses.kt`. The checks that matter:
   - `getIsAdsFreeUser` still gates the banner (`HomeFragment.showOrHideAdView`), the ad cards
     (`HomeFragmentPresenter`) and the consent form (`ApplicationStarter.requestAdvertTrackingConsent`).
   - `initTaboola` and `setupClaritySDK` are still the only places starting Taboola and Clarity
     (`grep -r "Lcom/taboola/android/Taboola;->init\|Lcom/microsoft/clarity/Clarity;->initialize"`).
   - New welcome pages: `ls smali*/com/mg/android/ui/fragments/onboarding/`; an information page
     with one button can be added to `ONBOARDING_INFO_PAGES`.
   - New SDKs: compare the manifest's `<provider>`, `<service>` and `<receiver>` entries with the
     component lists of the patches.
3. Test a fresh install on the emulator: welcome pages, home screen (scroll all cards), More tab.
4. Update `VERSION` in `weatherpro/shared/Constants.kt` and this file.

## Shared code

- `shared/ManifestPrivacy.kt`: `manifestPrivacyPatch(package, components, permissions, metaData)`,
  `AD_ID_PERMISSIONS`, `FIREBASE_PRIVACY_FLAGS`.
- `shared/WebBlockerPatch.kt` + extension `shared/WebBlocker.java`: every `WebViewClient` subclass
  asks `WebBlocker.interceptWebRequest` first (an existing `shouldInterceptRequest` is kept as
  `shouldInterceptRequest$morphe`); `enableWebBlocking("blockAds" | "blockTracking")` turns on a
  host list. Blocked hosts are logged with the tag `MorpheWebBlocker`.
