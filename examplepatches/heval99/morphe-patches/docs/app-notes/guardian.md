# The Guardian

`com.guardian`, `COMPATIBILITY_GUARDIAN`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Written 2026-10-15/16 against com.guardian 6.238.23405 (versionCode 23405), the STABLE
build: an owner-supplied APKCube bundle merged into one APK. The bundle's base.apk is signed
by Guardian (CN=Android, O=Guardian News and Media, SHA-256 4965429e...9e7d) with a Play
stamp; the merged APK's own signature no longer verifies (expected after the merge). No
packer, PairIP or app signature check. R8 renames the app's own classes in this build
(com.guardian.* and com.theguardian.* included), so every anchor is a string, a kept
library/Retrofit/app class name or a method shape.
Disable article limit (scope: no limit wall, warm-up prompt or offline wall; the free
sign-in gate is kept): GetMeterApiState, the only caller of the kept Retrofit
RetrofitApi.message (cross-checked by "Failed to get metering message for articleId: "),
returns None(shouldTrackArticleView=false) at entry (the None class is found by its
toString), so no meter request is made and no article view is counted. GetMeteringStateImpl
(the only (String, continuation) caller of it, cross-checked by the SignInWall and
OfflineWall singletons and "sign_in_date_key") returns that None instead of the
OfflineWall; its SignInWall branch is untouched.
Disable ads: the single GMA load method (strings "preparing ad request: %s", "No consent
given for google ads", "Forced ad failure"; AdManagerAdView second parameter) reports a
LoadAdError to the view's AdListener and returns before the GMA request and the Amazon APS
bid, like its own consent path; ShouldLoadAds (no-arg Z reading a RemoteSwitches$Companion$Key
and isPremium()) answers false. MobileAds, isPremium and UserTier are untouched.
GuardianSmokeTest asserts all four hooks.

Disable telemetry (added 2026-10-16, same build): SdkManager's gate, the only concrete
(Sdk)Z method that reads the Sdk's RemoteSwitches$Companion$Key field and calls isPremium()
(the Sdk data class is found by its "Sdk(remoteSwitchKey=" toString), answers false, the
app's own no-consent path: InitializeAvailableSdks deinitialises every SDK and Comscore,
Nielsen, Adjust, Braze, Permutive, Confiant, APS and Teads never start (Braze marketing
pushes and in-app messages go too). The Ophan uploader ((NativeAppSubmission)V with
"https://ophan.theguardian.com/mob" and "Ophan submission failed") returns at once, so the
worker drops the queued events. In the kept FirebaseAnalytics class the only instance (Z)V
(setAnalyticsCollectionEnabled) loads false first and the only (Bundle, String)V (logEvent)
returns at once; in Crashlytics (R8-renamed, found by getInstance's "FirebaseCrashlytics
component is not present.") the only instance (Z)V loads false first and the only
(String)V (log) returns at once. The push "received" beacon (the (Object)Object method
with the mobile-events notification/received URL) returns Boolean.FALSE before the request;
the notification is shown before it runs. The manifest gains
firebase_analytics_collection_deactivated=true. FCM, Remote Config, Sourcepoint, the
consent check and AcquisitionEventsService are untouched. GuardianSmokeTest asserts every
hook and the meta-data.

Decompile-checked 2026-10-16: a CLI build (no -f) with all three patches, every hooked
method and the manifest flag match. Resource names come out renamed (e.g. appBar).

Emulator 2026-10-16 (stock control, same test key): cold starts, onboarding, Settings and
Advanced Settings all render; FA logs "deactivated via the manifest", Adjust stays
disabled. The Sourcepoint consent screen shows on fresh installs of both builds; the
server decides (pv-data msgId 1511924). A WebView SIGSEGV in libmonochrome_64 at the same
pc hits stock too (environment). The emulator gets no ads and stock showed no meter
wall in about 11 articles, so ad removal and the article limit are verified in bytecode
only. FCM fails with the same 403 on stock (environment).

2026-10-25: updated to version 6.239.23439 (versionCode 23439; APKPure XAPK merged,
armeabi-v7a, same signer); GuardianSmokeTest passes; CLI (no -f) applies all 3 patches,
11 methods plus the manifest change, no string values changed (rule 12). The resource
rebuild renames 4 case-colliding id names (appBar/appbar, checkBox/checkbox) to id_0x...;
no code looks them up by name. Emulator not re-run for this bump.

2026-11-04: updated to version 6.241.23504 (versionCode 23504; Play download via gplaydl,
base + arm64 config splits merged, same signer 4965429e...). Since 6.240 R8 renames most of
the GMA SDK (LoadAdError is lt7, AdListener tc, onAdFailedToLoad tc.b, BaseAdView.loadAd b),
so the old prologue failed on "Could not find class LoadAdError". The app's ad funnel is
unchanged: the single load method (hl0.f(jd, AdManagerAdView), same three strings) still
makes the app's only Amazon APS request (DTBAdRequest) and the only GMA load; its callers are
AdvertCardView, the interstitial page and the article MPU runnable. Disable ads step 1 now
reads the error type, its 5-arg constructor, getAdListener and the listener's failure method
from the method's own "No consent given for google ads" block and builds the same prologue
from them; every AdListener subclass ignores the error code. ShouldLoadAds (h8c.a) is
unchanged. FingerprintProbe: all ten guardian fingerprints OK-unique. GuardianSmokeTest
passes (it reads the types the same way); CLI (no -f) applies all 3 patches; apkanalyzer
shows the prologue (getAdListener on p2, new lt7(3, "Ads disabled", ...), tc.b, return-void)
and h8c.a returning false. Emulator not run.

2026-11-16: added Spoof signature (issue #164, notifications do not work). Firebase
Installations sends the app's signing-certificate SHA-1 as X-Android-Cert, so the re-signed build
most likely gets 403 API_KEY_ANDROID_APP_BLOCKED and Pushy never gets an FCM token. The 2026-10-16
emulator note above saw the same 403 on its stock control, which was re-signed with the test key,
so its "(environment)" attribution is superseded by this cause. News alerts go FCM -> Pushy and
Disable telemetry is not on that path (only the received beacon); Braze-delivered marketing
pushes stay off while Disable telemetry is on. The shared builder routes every getPackageInfo call through the signature
extension with the original Guardian cert (SHA-256 4965429e...a9e7d, matches signatures above).
Cause analysis is static; runtime is NOT_RUN (no owner-approved emulator run).

2026-11-25: updated to version 6.242.23548 (versionCode 23548; Play download via gplaydl,
arm64 merge, same signer 4965429e...). GuardianSmokeTest passes (no separate old-vs-new dexindex diff was run; only obfuscated names rotated);
CLI (no -f) applies all 3 patches + Spoof signature. Emulator not run.

2026-12-03: updated to version 6.243.23599 (versionCode 23599, same signer cert 4965429e...).
FingerprintProbe: all ten guardian fingerprints OK-unique (R8 renames only; PushReceivedBeacon
body changed but is still unique). Disable article limit step 2 re-anchored: GetMeteringStateImpl
gained a List parameter, (String, ContinuationImpl) -> (String, ArrayList, ContinuationImpl), so
its shape check is now String first, continuation last, two or more parameters (GetMeterApiState
stays two). GuardianSmokeTest passes. Runtime NOT run.

## Until 25 December 2026, from inside the entry

2026-12-13: updated to 6.244.23684 (23684). Autopilot: smoke test PASS, matcher (CLI --validate) PASS, CLI without -f PASS, stock-vs-patched comparison PASS, semantic review PASS (decompile-verifier); runtime NOT_RUN.

2026-12-17: updated to version 6.244.23717 (versionCode 23717, same signer). The remote-switch key class moved from
com.guardian.util.switches.RemoteSwitches$Companion$Key to com.theguardian.remoteswitches.RemoteSwitches$Key, so ShouldLoadAds and the
SdkManager gate fingerprints (and the smoke test) now use the new name. GuardianSmokeTest PASS, FingerprintProbe 10/10 OK-unique, CLI 2.7.0
without -f applied all four patches; full comparison: 89 methods changed, all intended (getPackageInfo routed through the spoof extension,
ad load + ShouldLoadAds, metering, Firebase/Crashlytics/Ophan/push beacon/SDK gate), manifest gains only the analytics-deactivated
switch; the aapt2 resource dump differs only by the Windows case-insensitive id renames (rule 12). Runtime NOT_RUN.

2026-12-20 (6.244.23717, no target change): new Disable nags (the active-messages lambda passes its result
list through a new private static helper before the toSet return, which drops MessageIds of the chosen
build-time categories: onboarding, tooltips, cards, promos and the review request on, notification prompts
off; all 41 names mapped, LegacyPostContentOnboarding and MyGTabVisits stay stock, GuardianSmokeTest fails
on an unmapped name). Smoke test, real matcher (new fingerprints OK-unique), CLI apply without -f and a
stock-vs-patched comparison pass. Emulator: launches without a crash; the gated prompt itself was not reached.

2026-12-23: opt-in "Hide main tabs" (My Guardian, Podcasts, Puzzles not added to the tab list). Read in the 6.244.23717
dex; smoke test, real matcher
and CLI apply pass; runtime NOT_RUN.

## Newer notes

2026-12-26, "Hide headlines with chosen words" (off by default, words as a patch option, empty hides nothing). The app can hide
whole home sections but has no word filter. The kept wire models (`com.gu.mobile.mapi.models.v0`) are each built in one
place, from the server's answer, inside out. Their constructors pass the list through `HideHeadlines` (new extension
`guardian`) right before they copy it: Column drops hidden cards, Card hidden related articles, Row emptied columns, Collection and
List emptied rows. This covers both callers of the row builder without touching its loops.
- An emptied collection would keep its heading. `GetMapiCollectionsLinear` turns it into what a collection that failed to load
  is; the front leaves those out by itself, and nothing reads their exception.
- Layout and paging: the front and list code walks the columns and rows without fixed positions. A list page can be left with no
  rows; the next page key comes from the answer, not from the rows. With ads on, ad places are row numbers and may shift.
- Only what the filter itself emptied goes: a column, row or collection that loses its whole list is marked in a field the patch adds
  (`hevalEmptied`), and the next model out looks at the mark. What the server sends empty stays. A row with a web block (`thrasher`)
  is left as it is, and a title piece is never hidden: the app makes it from the collection, not from the cards.
- Offline download and the pre-cache read the same models, so a hidden article is not saved for offline either.
- A hidden collection can take a container that the app itself puts after it along; stock does the same for a collection that failed.
- Not covered: search, saved and related articles (other models), and cards without an article (web-only cards, puzzles, podcasts).
- The matcher ignores capitals, takes accented letters as letters, accepts both apostrophes and skips HTML tags. HTML entities are not
  decoded: the app draws title and trail text as they come, without an HTML step, so the feed has plain text.
- Not in stock: the settings strings cover notifications, offline reading, article screen, My Guardian and crosswords; "Hidden" is only the
  list of home sections, the "filter" strings are read or unread in saved and history, and the "keyword" strings are database, ad and tracking fields.
- An empty word list hides nothing and logs a warning while patching.
The 17 JUnit tests of the extension pass (plain javac). Unit and smoke tests, CLI apply without -f (defaults and all
opt-ins) and the stock comparison pass. On the emulator a card, a related article, a section with its heading and entries
of a topic list with a chosen word are gone and the others stay.

**2026-12-26.** Disable ads does not cover podcasts in articles: the app picks `adFreeUri` for premium users or when the SDK gate
answers false, and only Disable telemetry forces that gate. The same gate stops the Braze banners. Both descriptions say so now.
