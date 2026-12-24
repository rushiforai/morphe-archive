# One shared patch for OneTrust consent

Date: 2026-12-04, updated 2026-12-07 after a rebase onto dev and a device test. Prototype branch: `c/onetrust-universal` (local, not pushed).

## Verdict

A shared patch is feasible. The prototype applies cleanly to all 10 OneTrust
apps checked, across SDK releases from 202310 to 202610, and it fails with a
clear message on an app without OneTrust. On a Galaxy S25 it
answered Reuters' banner with every optional category off, opted
NewsNation out of the sale and sharing of personal data, which the stock app
turns on by default, and it kept a later choice made in the app's settings.

## The seam

Hook the SDK's own public class, `com.onetrust.otpublishers.headless.Public.OTPublishersHeadlessSDK`,
not the app's call sites. Every app keeps the names of this class and of
`startSDK`, `shouldShowBanner`, `showBannerUI`, and `saveConsent`, because
the host app calls them as a library API.

Hooking call sites, as C-SPAN's patch does, does not generalize. R8 moves
OneTrust's own UI and helpers out of `com.onetrust` in several apps: AP News
puts them under `net.nativo.android`, NBC News under `a.a.a`, and MS NOW in
the default package. A rule such as "rewrite every call from outside
`com.onetrust`" would then also rewrite the user's own taps in OneTrust's
banner and preference center.

The prototype makes three hooks inside the SDK class:

1. `startSDK(..., OTCallback)`, both overloads. The app's callback is wrapped
   in a `java.lang.reflect.Proxy` of `OTCallback`. On `onSuccess`, the
   extension saves `"Banner - Reject All"` if the banner is due, then calls the
   app's callback, which then finds nothing due. This is the step the Reuters
   and Al Jazeera patches take inside the React Native module, made general.
2. `shouldShowBanner()`. When the banner is due, the extension saves "Reject
   all" and the method returns false. A `ThreadLocal` guard lets the extension
   ask the real method without looping.
3. `showBannerUI(activity, ...)`, every overload. When the banner is due, it
   is answered and nothing is shown. The activity register is reused for the
   check, so the overload with no free register still works. A "Manage
   choices" link that calls it later still opens the banner, since by then it
   is no longer due.

`setupUI` needs no hook. In the older SDK it calls `showBannerReason()`, the
method behind `shouldShowBanner()`, and in every SDK the download hook has
already answered the banner before an app can call it.

The first successful download in a patched install also saves "Reject all"
when no banner is due, and records that once in the app's own
`msp_onetrust` preferences. That covers apps such as NBC News, which start
OneTrust but never show the banner, so every category stays at its opted-in
default. A choice the user makes later in the app's privacy settings is kept.

`"Banner - Reject All"` is the SDK's own Reject all action. It sets every
non-essential category to 0 and writes the opted-out IAB strings
(`IABTCF_*`, `IABGPP_*`, and `IABUSPrivacy_String`) that ad and analytics
SDKs read. All 10 builds contain that string and those keys.

## Apps and versions checked

All APKs are stock builds from Google Play, pulled with apkeep on
2026-12-04 and again on 2026-12-07 after the rebase. "Applied" means the Morphe CLI 2.6.3 run with only this patch
reported success. The smali was read back from the patched dex for NBC News
and Reuters.

| App | Version | OneTrust SDK | How the app reaches OneTrust | Applied |
| --- | --- | --- | --- | --- |
| Reuters | 8.1.0 | 202610.1.0 | React Native module | Yes |
| Al Jazeera | 12.3.0 | 202601.2.0 | React Native module | Yes |
| NewsNation | 510.3.0 | 202601.1.0 | React Native module | Yes |
| C-SPAN Now | 1.25.0 | 202408.1.0 | Native, obfuscated app code | Yes |
| CNBC | 8.8.2 | 202510.2.2 | Native wrapper, `OneTrustManager` (names kept) | Yes |
| MS NOW | 14.7.1, 14.8.0 | 202510.2.2 | Native, obfuscated; OneTrust compose UI in default package | Yes |
| NBC News | 15.0.1 | 202310 (code 202310270) | NBC wrapper, `com.nbc.analytics.OneTrustComponent` | Yes |
| USA Today | 8.15.0 | 202406.1.0 | Gannett wrapper, `ConsentService`, plus OneTrust's Flutter plugin | Yes |
| AP News | 6.33 | 202604.2.0 | Native; R8 moved code under `net.nativo.android` | Yes |
| ABC News | 8.101.0 | 202503.2.0 | Disney wrapper, `com.disney.libmarketingprivacy` | Yes |
| Fox News | 5.52.0 | none | Not OneTrust | Fails: "This app does not bundle the OneTrust SDK" |

CBS News and CNN do not bundle OneTrust's SDK. CNN runs Warner Bros.
Discovery's own consent manager against OneTrust's servers, so this patch
does not reach it.

## Device test

Galaxy S25 (US), 2026-12-07, patched with only this patch and installed
from the CLI build. The test builds were uninstalled afterward.

- NewsNation 510.3.0. No banner was due, so the extension logged "no banner
  was due; rejected all once for this install". The app opened normally.
  Under Menu > Your Privacy Choices, "Share Or Sale of Personal Data" was
  off. The stock build, installed afterward on the same phone, shows no
  banner and has that toggle on. After the toggle was turned on in the
  patched build and confirmed, it stayed on across a force stop and
  relaunch, and the extension did not reject again.
- ABC News 8.101.0. The same once-per-install reject was logged on the first
  launch, and onboarding and the home feed worked. Its privacy screen was not
  found in the app's menus, so the saved state there was not checked.
- Reuters 8.1.0. The banner was due on the first launch. The extension
  logged "consent banner answered: rejected all", and the app opened to the
  home feed with no banner. Under Menu > Support & Legal > Manage Your
  Privacy Choices, the banner still opens on request, and its purposes
  screen shows User Analytics, Functional, and Marketing & Advertising off.
- MS NOW 14.8.0. The banner was due at launch and was answered the same way,
  before the welcome screen. The onboarding step that saves "Allow All" in
  the stock app comes after an account screen, so that path was not run.
  The welcome screen's "Your Privacy Choices" link opens a cookie notice
  with no category toggles, so the saved state was not visible there.
- NBC News 15.0.1. No banner was due, and the once-per-install reject was
  logged. The home feed worked. Its privacy settings sit behind an
  NBCUniversal profile, so the saved state was not checked.

## What apps read afterward

The apps read consent only to decide which ad and analytics SDKs to start
and which privacy strings to send. CNBC, for example, reads group `C0004`
(targeting), the US category `OSSTA_BG`, and per-SDK status before it starts
those SDKs. No app checked reads OneTrust to gate sign-in, playback, or a
paywall, and the patch does not touch any of those paths.

## Existing patches it could replace

| Patch | Replace? | Notes |
| --- | --- | --- |
| Reuters "Skip cookies" | Yes | Same mechanism, one level lower. |
| C-SPAN Now "Skip cookies" | Yes | Its call-site rewrite becomes unnecessary. |
| MS NOW "Block analytics" `dataSale` option | Yes | The app saves "Allow All" only when `shouldShowBanner()` is true; the hook answers first and returns false. |
| NBC News "Block analytics" `dataSale` option | Probably | The once-per-install reject covers the same gap. NBC's own `optOutOfSaleOfData` may set NBC-side flags too; confirm on a device first. |
| Al Jazeera "Skip cookie settings" | No, not as is | It keeps Functional on for embedded posts. With both enabled, the shared hook rejects first, the banner is no longer due, and Al Jazeera's patch then skips turning Functional back on. The shared patch needs a "keep functional" option (the Al Jazeera code finds the group by name) before it can replace this. |
| AP News "Skip ad personalization" | No | The welcome gate is AP's own fragment. The shared patch would only make the OneTrust save underneath it a rejection. |
| CNN `dataSale` option | No | No OneTrust SDK in the app. |
| CNBC "Fix launch with DNS blockers" | No | Unrelated: it handles a failed download. |
| NPR `dataSale` option | No | OneTrust there runs in a WebView. |

It would add OneTrust coverage to NewsNation, CNBC, USA Today, AP News, and
ABC News, which have no consent patch today.

## Risks

- Partly device-tested. The banner path works on Reuters and MS NOW, and the
  first-run save works on NewsNation, NBC News, and ABC News. MS NOW's
  "Allow All" onboarding step needs an account and has not run. The IAB
  strings were not read, because the release builds cannot be inspected
  with `run-as`.
- Wrappers that keep their own consent state. Disney's
  `libmarketingprivacy` (ABC News), NBC's `OneTrustComponent`, and Gannett's
  `ConsentService` may cache a consent of their own or call `saveConsent`
  with "Allow All" on a path that does not check `shouldShowBanner()`. The
  prototype does not rewrite an app's own "Allow All" save, since OneTrust's
  banner makes the same call when the user taps it.
- Categories an app needs. Al Jazeera needs Functional for embeds. Other apps
  may need Functional or Performance for something visible; this has not
  been seen in the 10 apps, but a "keep functional" option would cover it.
- Packaging. A universal Morphe patch with no compatibility list is offered
  for every app, and on an app without OneTrust it stops the whole patch run.
  The prototype is therefore off by default. For release, a compatibility
  list of the OneTrust apps, with the patch on by default, is the safer
  form. The `rejectOneTrustConsent()` helper can also be called from each
  app's existing "Skip cookies" patch.
- Future SDKs. The hooks depend only on the public method names and the
  `OTCallback` interface. If OneTrust renames them, the patch throws at
  patch time, not at run time.

## Prototype

- `patches/src/main/kotlin/semicoloncolonel/mobilestream/patches/shared/privacy/RejectOneTrustConsentPatch.kt`:
  the "Reject OneTrust consent" patch (Privacy, off by default, no
  compatibility list) and the `rejectOneTrustConsent()` helper.
- `extensions/extension/src/main/java/semicoloncolonel/mobilestream/extension/shared/privacy/OneTrustConsent.java`:
  the runtime side, which calls the SDK by reflection.
- `extensions/proguard-rules.pro`: a `-keep` rule for the extension class.

Built with JDK 17 (`./gradlew :patches:buildAndroid`).
