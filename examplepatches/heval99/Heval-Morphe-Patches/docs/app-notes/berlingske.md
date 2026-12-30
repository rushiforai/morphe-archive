# Berlingske

`com.mecom.Berlingske`, `COMPATIBILITY_BERLINGSKE`. New notes go at the end; the rules are in [README.md](README.md).

## Until 25 December 2026, from above the entry in Constants.kt

Verified 2026-11-08 against com.mecom.Berlingske 4.5.8 (versionCode 117085, Google Play split
set merged with APKEditor; launcher label "Berlingske"; signer O=Berlingske Media AS, cert
SHA-256 80d91716...ed92). Small native news app, 31k methods, no ad SDK. Its only telemetry is
Firebase Analytics (the public class is R8-shrunk to logEvent/setUserProperty/setCurrentScreen)
plus Crashlytics; "Disable telemetry" no-ops those three event methods and sets six Firebase
manifest switches while leaving the components registered - the app calls
FirebaseAnalytics.getInstance from a wrapper, so removing the component would fail. The app
is a WebWrapper: articles load in WrapperActivity's WebView, so "Disable ads" adds the
blocking shouldInterceptRequest to WrapperActivity$a (a WebViewClientCompat) and the
website's ad/tracking hosts get an empty response; every other callback still runs. The
article paywall is server-side. Smoke tests and CLI without -f pass; not run on a device.

2026-11-11: checked against the Jyllands-Posten client-replacement bug in the webviewads
extension. Not affected: this patch never calls AdBlock.install; it adds the override to the
app's own client and uses only isAdUrl/emptyResponse. BerlingskeSmokeTest and CLI without -f
pass with the updated extension.

2026-12-24: "Follow system text size": the kept WrapperActivity.onCreate passes round(100 * fontScale) to its
WebView's setTextZoom instead of a fixed 100, so nothing changes at the normal font size. BerlingskeSmokeTest;
seen on the emulator. B.T. runs the same code and is not covered.

## Newer notes

2026-12-25: "Follow system text size" also covers B.T. (same patch, see [bt.md](bt.md)).

2026-12-26 (4.5.8, seen on the emulator, "Follow system text size"): text is larger at 1.3 and the layout holds.

**2026-12-26.** The smoke test applies all patches of the app in one run (before: one run per patch).
