# Moon+ Reader

`com.flyersoft.moonreader`, `COMPATIBILITY_MOONREADER`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-10-06 against com.flyersoft.moonreader 10.7 (versionCode 1007000,
universal APK from APKPure). All ads run through the app's own unobfuscated ad
manager com.flyersoft.components.MrAd, whose private static no-arg boolean
disableAds() gates every ad path: the MrAd constructor returns before
initializing the ad SDK (AdMob + Facebook Audience Network) when it is true,
and the interstitial/exit/rewarded show paths consult it first. MrAd is the
only app class that touches the ad SDK, so forcing that one consumer true
disables banner, interstitial, exit and native ads. isProVersion only
distinguishes the separate paid Pro listing (backup suffixes .mrpro/.mrstd).
(The 2026-10-06 note "no in-app premium gate; ads-only" was wrong: see 2026-12-15.)

2026-10-12 APK-finder audit: only distributed as a split bundle (APKMirror BUNDLE /
APKPure-Uptodown XAPK), so apkFileType is APKM; any "universal APK" note below is outdated.

2026-10-25: updated to version 10.8 (versionCode 1008000; APKPure XAPK merged, same signer);
MoonReaderSmokeTest passes on patcher 2.0.0; anchors unchanged.

2026-12-15: added Enable Premium on the same 10.8 APK. The free app has an in-app Pro
subscription: static A.isPro() (isProVersion || subscribeAdFree, the latter saved on the
device by ActivityMain.saveSubscribeResult) is the only Pro gate, with 40 callers, and every
A.showBuyDialog caller checks it first. The patch forces isPro() true (anchor: kept class
com.flyersoft.tools.A + name isPro, static ()Z); the isProVersion field and its 8 readers
(backup suffixes, file names, wording) stay stock. Moon+ bundles no analytics or crash SDK
(only the ad SDK's internal measurement proxy), so there is no Disable telemetry.
MoonReaderSmokeTest and the real matcher verified; CLI 2.7.0 without -f applied it and the full comparison
shows only A.isPro changed (no isProVersion reader touched). Runtime NOT_RUN.

2026-12-15: the fixture is now the Google Play arm64-v8a build of 10.8 (sha256 a738dbf4...6596, same signer;
the old APKPure XAPK was armeabi-v7a only); MoonReaderSmokeTest and the real matcher (2/2 OK-unique) pass on it.

2026-12-20 (10.8): Disable ads step 2: MobileAdsInitProvider.attachInfo only calls super and returns, so the ad
SDK no longer starts at launch. MoonReaderSmokeTest PASS; FingerprintProbe 3/3 OK-unique; CLI without -f + full
comparison (2 methods). Runtime stock vs patched: launch, rotation, background, no crash. Telemetry: still no
analytics or crash SDK.

2026-12-22: updated to version 11.0 (versionCode 1100004, Play arm64, same signer). 11.0 is obfuscated (A is
now C3/g, MrAd is r3/e), logic unchanged, so the fingerprints find both gates by what they read: isPro as the
()Z reading the boolean loaded from "subscribeAdFree" and one more, the ad gate as the ()Z of the class with
the rewarded-video log text that reads a boolean and an int. All automatic ad paths (constructor, D, J, v) ask
that gate. Still no analytics or crash SDK. MoonReaderSmokeTest PASS, CLI 2.7.0 --validate without -f, full
comparison: 3 changed methods. Runtime stock vs patched: launch, rotation, background, no crash; the stock
"Remove Ads" menu row still shows and opens the app's own offers.

## Newer notes

2026-12-26 (11.0): Disable ads also hides the side menu's "Remove Ads" row (id/removeAdButton) and the line above it
(id/adLine), in ActivityMain right after each view is looked up; the two are found by their resource ids. The app's own
code that would show them again is skipped for this package. Unit and smoke tests, CLI apply without -f (defaults and all
opt-ins) and the stock comparison pass. Emulator: stock has the row and the line, patched has neither and all
other rows are the same; a book opens and turns pages.
