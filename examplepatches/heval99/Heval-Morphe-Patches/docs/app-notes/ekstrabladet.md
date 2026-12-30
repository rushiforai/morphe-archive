# Ekstra Bladet

`dk.ekstrabladet.breakingnews`, `COMPATIBILITY_EKSTRABLADET`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-11-08 against dk.ekstrabladet.breakingnews 2026.09.20 (versionCode 90318107,
Google Play arm64-v8a split set merged with APKEditor; launcher label "Ekstra Bladet";
signer CN=Spoiled Milk, cert SHA-256 7a866b4e...80d2). Native Kotlin app, 67k methods.
No ad SDK: there is no ad-unit string, the app code never references a public ad API, and
the bundled Google Mobile Ads classes are only the manifest entry points. Telemetry is
Firebase Crashlytics (plus the Sessions component) and the JPPol Snowplow tracker that sends
button, screen, WebView and media events to c.ekstrabladet.dk; there is no Analytics,
AppsFlyer, Adjust, Branch, Amplitude or Mixpanel. "Disable telemetry" sets the five
Firebase/ad-ID manifest switches, removes the Crashlytics component and makes the Snowplow
tracker's single emit method return at once; Pushwoosh's Firebase Messaging services are
untouched. Smoke test and CLI without -f pass; not run on a device.

## Newer notes

2026-12-26, two patches in the one method that sets up every WebView (found by "SnowplowWebInterfaceV2" and its calls to
setTextZoom and setMediaPlaybackRequiresUserGesture; one match in 2026.09.20). The app has no setting for either.
- "Follow system text size" (on, as in Berlingske and B.T.): the text zoom was a fixed 100; it is now the system font scale.
- "Mute video autoplay" (off by default; first called Turn off video autoplay): the app turned Android's "a tap is needed" off; it is on again. The app's
  `false` is used by later calls too, so `true` has a register of its own. Podcasts play in the app's own player (media3),
  so they need no extra tap. Sound or video inside a page does. Chromium still lets a silent
  video start by itself: on the emulator the picture starts and the sound waits for a tap.
Not in stock: the app's own resource strings have no text size or video setting (its menu text is about logging in and out);
"font_size", "text_size" and "autoplay" occur in the dex only in SVG, ad and Cast code; each of the two web settings has one caller
outside the ad SDKs, with a fixed value. A choice on the web pages themselves cannot be seen from the APK.
Unit and smoke tests, CLI apply without -f (defaults and all opt-ins) and the stock comparison pass. On the emulator the
article text follows the system size, videos start without sound until a tap and a podcast plays after one tap.
