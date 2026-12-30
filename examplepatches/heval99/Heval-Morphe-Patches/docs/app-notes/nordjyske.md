# Nordjyske

`dk.nordjyske.reader`, `COMPATIBILITY_NORDJYSKE`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-11-08 against dk.nordjyske.reader 8.0.17 (versionCode 2012312510, Google Play
arm64-v8a split set merged with APKEditor; launcher label "Nordjyske"; signer
O=NORDJYSKE Medier A/S, cert SHA-256 485110a9...da31). PugPig Bolt reader app, 260k methods.
Ads are served by PugPig's GoogleMobileAds module (Google Ad Manager): adViewForId builds and
loads an AdManagerAdView, presentInterstitialAdViewForId loads AdManagerInterstitialAd and
registerWebAdView wires the WebView bridge. "Disable ads" returns null from adViewForId (the
module's own pre-sdkReady path) and returns early from the other two plus destroyAdView, which
would otherwise cast the null view. The SDK stays initialised; nothing calls a load.
"Disable telemetry" sets the Firebase/ad-ID manifest switches and makes PugPig's
AnalyticsDispatcher sendEvent/setScreen/setUserInfo return at once, which drops Firebase,
Mixpanel, Facebook and the publisher's endpoint at one choke point; OneSignal push is
untouched. "Unlock articles" forces Story.isEntitled() true, which is the gate behind every
paywall manager (isLocked() is !isEntitled()). Runtime-verified 2026-11-08 on the emulator
with the signed stock control: stock opens the subscription screen ("Du skal have et
abonnement...") while the patched build renders the full article. The website still uses
Poool and stays paywalled; only the app's story JSON is unlocked. Smoke test and CLI without
-f pass.

2026-11-08: the Firebase switches (Analytics, ad ID, Crashlytics, Sessions; the four PugPig
apps bundle no Performance) moved from the manifest to the bytecode (shared
forceFirebaseManifestSwitches), so the resource table is no longer re-encoded (Fyens, Stiften
and JydskeVestkysten had id/imageView+imageview and webView+webview renamed to type_0x...).
Smoke-tested on all four APKs only; no CLI run or device run since.

## Until 25 December 2026, from inside the entry

2026-12-18: updated to 8.0.21 (2012312511, Play arm64-v8a, same signer). NordjyskeSmokeTest, CLI without -f
and the full stock-vs-patched comparison verified; runtime NOT_RUN.

## Newer notes

2026-12-26, "Article line spacing" (off by default; 1.4, 1.6, 1.8, 2.0 or 2.2; all four PugPig papers): the app has a font size
setting but none for line spacing. `WebViewHelper.injectFontSize` sets the root font size with a script; the article page's
client (`ContentWebLayout$ContentWebViewClient`) calls it in `onPageCommitVisible` and `onPageFinished`. The patch adds
`hevalLineSpacing` beside it, with the same `isBridgeSafeUrl` check, and calls it right behind both: one style element
(`p{line-height:N!important}`), added once per page. The number has no unit, so it grows with the app's font size. Front pages
and other lists have clients of their own and are not touched. Same code in Nordjyske 8.0.21 and Fyens, Stiften and
JydskeVestkysten 15.32. Assumed, not seen: the article text is in `<p>` elements whose inner elements set no line height.
Not in stock: the settings screen has text size (`settings_textsize_accessibility`), dark mode, timelines and account rows; no
resource or dex string of the app names line spacing or line height, and it has no other script that sets one.
Unit and smoke tests, CLI apply without -f (defaults and all opt-ins) and the stock comparison pass. Emulator (8.0.21,
same article): 66 px between lines at 1.4, 95 px at 2.0 and 90 px without the patch, text size the same. So Nordjyske's own
spacing is about 1.9 (the other three papers: 1.5), and the first default, 1.8, made it tighter. The default is 2.0 since
then, 2.2 was added and the options have no names like "Wide" any more. 1.6, 1.8 and 2.2 were not looked at on screen.

**2026-12-26.** The smoke test applies all patches of the app in one run (before: one run per patch).
