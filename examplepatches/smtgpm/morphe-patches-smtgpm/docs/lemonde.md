# Le Monde patches: technical notes

All four patches applied individually and together to the base APK of **Le Monde 9.31.1
(versionCode 910020242)**, package `com.lemonde.androidapp`, from the APKMirror APKM.
The supported target is arm64-v8a. The emulator results below are from 9.30.

| Item | Value |
|---|---|
| Signer certificate SHA-256 | `336442fd1215ad47bca178808e1da6a875a79bbe1c62f6d5aea6e44ae76d6dff` |
| Code | Kotlin, R8-obfuscated; the JSON model classes keep their names (Moshi), and so does the `fr.lemonde.foundation.parsing` library; some React Native screens |
| Configuration | `apps.lemonde.fr` configuration JSON (copies in `assets/conf/`), refreshed every 5 to 10 minutes: section `third_parties` with an `active` flag per service, section `cmp` for the consent tool |
| Ads | Google Ad Manager (prestitial at launch, `google_ad` feed elements), Outbrain (`outbrain` elements, article widgets), Teads, `sponsored_content` elements |
| Trackers | Amplitude (with session replay), AppsFlyer, Piano Analytics / AT Internet, Firebase Analytics, Forecast (Le Monde's own, also "consentless"), "generic" (doubleclick audience) |

The home page and the sections are server-driven lists of elements (`/aec/v2/<edition>/home`),
parsed by `fr.lemonde.foundation.parsing.PolymorphicWithTypeJsonAdapter`: the `type` list picks
the model class (enum `sw7` in 9.30), and an unknown type parses to null and is skipped.

## Patches

| Patch | Source | How | Tested |
|---|---|---|---|
| Remove ads | `lemonde/ad/RemoveAdsPatch.kt` | The `active` constructor parameter of `GoogleAdsConfiguration` and `TeadsConfiguration` (the `outbrain` section) is set to false. In `PolymorphicWithTypeJsonAdapter.fromJson`, the element is passed through `FeedFilter.removeAd` right after its cast to `Map`; ads (`google_ad`, `outbrain`, `teads`, `sponsored_content`) become null, which the next instruction already handles. WebView ad hosts are blocked. | Emulator, fresh install, French edition: no launch ad, home page without "Publicité" or gaps, article without the Outbrain widget (`widgets.outbrain.com` blocked). |
| Disable analytics and tracking | `lemonde/misc/privacy/DisableTrackingPatch.kt` | `active = false` for Amplitude, AppsFlyer, Piano, Firebase, Forecast and generic analytics. Firebase manifest flags, AppMeasurement components and ad ID permissions removed, WebView tracker hosts blocked (`forecast.lemonde.fr` is blocked in every article). Batch (push), Purchasely, capping and Twipe are left alone. | Emulator: no tracker SDK log lines. |
| Add link to read full article under paywalls | `lemonde/layout/ArchiveLinkPatch.kt` | Article pages are built in the app from the configuration's HTML templates (`WebviewTemplate`, keys `content` and `hash`). The constructor's `content` parameter (found by its JSON name) goes through `ArchiveLink.addToTemplate`, which adds a script before `</body>` of the templates that already run scripts (not `share_email`). On a page with a paywall (`#bloc_paywall .paywall-view-more`, the "Voir plus" button), the script adds a "Lire sur archive.is" link under it; a tap opens `https://archive.is/<YYYYMMDD of the tap>/<og:url of the page>` in the browser. | Emulator: paywalled article (Budget 2027, 6820643) shows the button under "Voir plus"; the tap opened `https://archive.is/20261211/https://www.lemonde.fr/politique/article/2026/12/11/...html` in Chrome. Live pages have no "Voir plus" and get no button. |
| Disable cookie notice | `lemonde/misc/consent/DisableConsentScreenPatch.kt` | `CmpConfiguration` gets `active = false`: no notice and no "Cookie settings" entry. Article pages then report "consent string null" (no consent given). | Emulator, fresh install: home page right after the edition choice. |

## After an app update

Every class the patches use is listed in
[`lemonde/shared/AppClasses.kt`](../patches/src/main/kotlin/app/smtgpm/patches/lemonde/shared/AppClasses.kt).
They are model and library classes that keep their names in every build. The `active` flag is
found by its JSON name (the `@Json(name = "active")` annotation of the constructor parameter), not
by its position. A patch that cannot find its target stops with a message naming it.

1. Patch the new APKM with all patches. If one fails, decode the base APK (`apktool d base.apk`).
2. Find what moved:
   - Configuration classes: `grep -rl 'name = "active"' smali*/com/lemonde/androidapp/application/conf/`.
     A new section in `assets/conf/configuration-phone-free.json` → `third_parties` may be a new
     tracker: add its model class to `Configuration` and to the patch.
   - Feed elements: `grep -rn '"google_ad"' smali*` finds the enum of element types; new ad types
     (look at `/aec/v2/free-android-phone/home`) go to `AD_TYPES` in `extension/lemonde/FeedFilter.java`.
   - New SDKs: compare the manifest's components with the patches' lists, and new ad or tracker
     hosts seen in the articles with the lists in `extension/shared/WebBlocker.java`.
   - Archive link: the paywall markup is in the article JSON
     (`/aec/v1/free-android-phone/article/<id>`, `element` HTML): if `#bloc_paywall` or
     `.paywall-view-more` change, update the selectors in `extension/lemonde/ArchiveLink.java`.
3. Test a fresh install: edition choice, home page (scroll to the end), a paywalled article to
   the bottom (archive.is button under "Voir plus"), and `adb logcat -s MorpheWebBlocker` for the
   blocked hosts. Open an article directly with
   `adb shell am start -a android.intent.action.VIEW -d lmfr://fr/element/article/<id>`.
4. Update `VERSION` and `VERSION_CODE` in `lemonde/shared/Constants.kt` and this file.

The shared code is described in [weatherpro.md](weatherpro.md#shared-code).
