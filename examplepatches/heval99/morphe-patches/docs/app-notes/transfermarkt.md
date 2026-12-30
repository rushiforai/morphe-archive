# Transfermarkt

`de.transfermarkt.v2`, `COMPATIBILITY_TRANSFERMARKT`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Written 2026-10-17 against de.transfermarkt.v2 4.3.2 (versionCode 2075, Play bundle merged).
Signed with the Play App Signing key, cert SHA-256 69932f3c...4f08 (the merge breaks the
signature). The app is a Cordova + Ionic Angular web app in assets/www; the native plugins
keep their class names. A shared extension (extensions/transfermarkt) checks each WebView
request's host against a suffix blocklist and answers an empty 200 script on a match, because
the app's CMP / Adobe / SDG loaders only continue on script.onload. The hook goes at the start
of every concrete shouldInterceptRequest(WebView, WebResourceRequest) on Cordova's
SystemWebViewClient and its subclasses (4.3.2: the base class and the live client,
IonicWebViewEngine$ServerClient); InAppBrowser's client is not touched. Transfermarkt's own
hosts, Bitmovin, YouTube, Twitter and the Sourcepoint consent dialog are never blocked.
  - Disable ads: the admob-plus webview-ad lambda that calls MobileAds.registerWebView and logs
    "Integrated the WebView API for Ads in " returns at once; rule 9: every MobileAds static
    void returns at once (initialize and registerWebView mandatory; the web app never calls
    admob-plus start, and AdMob.execute is not touched); ad hosts (Ströer SDG, Yieldlove,
    Adscale, DoubleClick/GPT/AdSense, Outbrain, oddsserve) are blocked. A raw-resource step
    (no resource table re-encode, rule 12) hides <app-adtags>/<app-odd-banner> with a style
    before index.html's </head>, makes the main.<hash>.js AdtagService refreshAds /
    refreshSingleAds / appendAdtags / loadInterstitial (each the only definition with a
    parameter list) return at once, and empties the Outbrain feature's allow list.
    setGTM / adobeInit are not stubbed (dataLayer / tmAnalytics must exist).
  - Disable telemetry: Google Tag Manager / Analytics, Adobe (adobedtm, omtrdc, demdex), m6r
    and INFOnline hosts are blocked; cordova-plugin-idfa's getInfo (AdvertisingIdClient call +
    "aaid"/"trackingLimited") answers {aaid:"", trackingLimited:true}. No Firebase Analytics.
Consent (Sourcepoint), billing, login and push (OneSignal) are untouched.
TransfermarktSmokeTest asserts every hook and asset edit. Decompile check passed. Emulator
(morphe-play, arm64 under translation) 2026-10-17, stock re-signed vs both patches: no crash,
consent dialog still shown, home / article / match / player pages render with no ad frames or
gaps (stock showed banners), back button works. Push: neither run logged a token or a
Firebase error, so re-signed push is undetermined (same in stock).

2026-12-22: updated to version 4.4.2 (versionCode 2082, Play, same signer), no patch code changed (the test now
ignores main.js local names). TransfermarktSmokeTest PASS, CLI 2.7.0 --validate without -f applied the three
patches, full comparison: 7 changed methods + the extension, index.html and main.<hash>.js. Runtime NOT_RUN.

## Until 25 December 2026, from inside the entry

2026-10-28: updated to 4.3.3 (versionCode 2078, arm64-v8a, same Play signer).
Disable ads and Disable telemetry apply unchanged: smoke test green and CLI without -f
applied both.

2026-11-27: updated to 4.4.0 (versionCode 2080, same Play signer). R8 now renames Cordova's CallbackContext
(org.apache.cordova.d, success(JSONObject) -> f), moved the AdvertisingIdClient call into a wrapper and reshaped the
WebView ad-integration guard, so: Disable ads forces that guard false, neutralises MobileAds.setPlugin and finds the
SystemWebViewClient / Ionic ServerClient by shape; Disable telemetry anchors IdfaPlugin.getInfo by class + name + one
parameter + the "aaid"/"trackingLimited" strings and reads the callback type and success() from the original body.
Smoke test passed; CLI without -f applied both patches. Runtime not run. 4.3.3 dropped.

2026-12-07: updated to 4.4.1 (2081, Play arm64-v8a, same signer). TransfermarktSmokeTest and CLI without -f verified; runtime NOT_RUN.

2026-12-15: added Disable rating prompts on the same 4.4.1 (held APK = target), a raw-asset step like Disable
ads' (no resource table re-encode): index.html gets app-apprating{display:none!important} before </head>, and
main.<hash>.js (found from index.html's script tag; the rating service checked by its "Dialog (App-Bewertung)"
category) has checkAppRatingStatus() return at once, so the home feed's rating card stays invisible and the
AppRate plugin is never called (nothing left pending). TransfermarktSmokeTest asserts both edits exactly;
CLI 2.7.0 without -f applied it, and the stock-vs-patched comparison shows only index.html and main.<hash>.js
changed. Runtime NOT_RUN.

2026-12-23: "Disable update prompts" (optional alert only) and the opt-in "AMOLED black", "Hide main tabs" and "Default start
tab", all edits in assets/www. Every edited text occurs once in 4.4.2; smoke test
and CLI apply pass; runtime NOT_RUN.

2026-12-24: opt-in "Open Home on My club", three edits in the Home script (each text occurs once in 4.4.2).

## Newer notes
